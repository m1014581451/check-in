const app = getApp();

Page({
  data: {
    weeks: ['日', '一', '二', '三', '四', '五', '六'],
    currentYear: 0,
    currentMonth: 0,
    blankDays: [], 
    daysInMonth: [], 
    
    // 统计数据
    streak: 0,          
    completedDays: 0,   
    totalDays: 0,       
    percentage: 0,      
    ringRotate: 0,      
    
    // 交互状态
    selectedDate: null,
    selectedData: [],
    isLoading: false,
    
    // 缓存当月的热力图数据
    heatmapCache: {}, 

    // ✅ 新增：挑战筛选相关数据
    allProjects: [],            // 所有原始挑战 (含 active/completed)
    displayProjectList: [],     // 横向滚动条显示的挑战 (截断后)
    currentProjectId: 'all',    // 当前选中的挑战 ID ('all' 代表全部)
    currentProjectName: '全部挑战',
    
    // ✅ 新增：弹窗控制
    showProjectModal: false,
    searchKeyword: '',
    filteredActiveProjects: [],   // 弹窗中过滤后的活跃挑战
    filteredCompletedProjects: [] // 弹窗中过滤后的历史挑战
  },

   onLoad() {
    const now = new Date();

    // 2. 初始化挑战列表 (获取用户参与的所有挑战)
     this.initProjectList();

    // 3. 初始化日历 (默认显示全部挑战)
     this.initCalendar(now); 
  },

  /**
   * 页面显示时刷新数据（从其他页面返回时触发）
   */
  async onShow() {
    console.log('📅 日历页面显示，检查是否需要刷新');
    
    // 如果已经加载过数据，则重新刷新
    if (this.data.currentYear > 0) {
      try {
        // 重新加载当月日历数据
        const now = new Date(this.data.currentYear, this.data.currentMonth - 1, 1);
        await this.initCalendar(now);
        
        console.log('✅ 日历数据已刷新');
      } catch (err) {
        console.error('刷新日历数据失败', err);
      }
    }
  },

  /**
   * ✅ 新增：初始化挑战列表
   * 调用接口获取用户参与的挑战，区分状态
   */
  async initProjectList() {
    wx.showLoading({ title: '加载中...', mask: true });
    try {
      const res = await app.request({
        url: '/api/checkin/project/my-list',
        method: 'GET'
      });

      console.log('✅ 获取挑战列表成功', res);

      const projectsWithAll = [
        { id: 'all', name: '全部挑战', status: 1, isVirtual: true },
        ...res.map(item => ({
          id: item.id,
          name: item.name,
          status: item.status,
          iconKey: item.iconKey,
          colorKey: item.colorKey,
          isCreator: item.isCreator,
          isVirtual: false
        }))
      ];

      this.setData({ 
        allProjects: projectsWithAll 
      });
      
      this.updateDisplayList();

    } catch (err) {
      console.error('获取挑战列表失败', err);
      wx.showToast({ title: '加载挑战列表失败', icon: 'none' });
      
      const mockData = [
        { id: 101, name: '🏃 晨跑挑战', status: 1 },
        { id: 102, name: '📖 每日阅读', status: 1 },
        { id: 103, name: '🧘 冥想练习', status: 1 }
      ];
      this.setData({
        allProjects: [{ id: 'all', name: '全部挑战', status: 1, isVirtual: true },
        ...mockData]
      });
      this.updateDisplayList();
    } finally {
      wx.hideLoading();
    }
  },

  /**
   * ✅ 核心逻辑：根据状态和搜索词，计算横向列表和弹窗列表
   */
  updateDisplayList() {
    const { allProjects, currentProjectId, searchKeyword } = this.data;
    
    let activeProjects = allProjects.filter(p => p.status === 1 && p.id !== 'all');
    let completedProjects = allProjects.filter(p => p.status === 0);

    if (searchKeyword) {
      const keyword = searchKeyword.toLowerCase();
      activeProjects = activeProjects.filter(p => p.name.toLowerCase().includes(keyword));
      completedProjects = completedProjects.filter(p => p.name.toLowerCase().includes(keyword));
    }

    let displayList = [...activeProjects];
    
    const currentSelectedProject = allProjects.find(p => p.id === currentProjectId);
    
    if (currentProjectId !== 'all' && currentSelectedProject) {
      if (currentSelectedProject.status === 0) {
        displayList = [currentSelectedProject];
      } else {
        const exists = displayList.find(p => p.id === currentProjectId);
        if (!exists) {
          displayList.unshift(currentSelectedProject);
        }
      }
    }

    if (displayList.length > 6) {
      displayList = displayList.slice(0, 6);
    }

    this.setData({
      displayProjectList: displayList,
      filteredActiveProjects: activeProjects,
      filteredCompletedProjects: completedProjects
    });
  },

  /**
   * 初始化日历核心逻辑
   * @param {Date} date 基准日期
   */
  async initCalendar(date) {
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    const { currentProjectId } = this.data;
    const cacheKey = `${year}-${month}-${currentProjectId}`;

    const firstDayOfWeek = new Date(year, month - 1, 1).getDay();
    const daysCount = new Date(year, month, 0).getDate();
    const today = new Date();
    const isCurrentMonth = (year === today.getFullYear() && month === today.getMonth() + 1);

    const blankDays = Array(firstDayOfWeek).fill(0);
    
    const daysInMonth = [];
    for (let i = 1; i <= daysCount; i++) {
      const currentDateStr = `${year}-${String(month).padStart(2, '0')}-${String(i).padStart(2, '0')}`;
      daysInMonth.push({
        day: i,
        date: currentDateStr,
        level: 0,
        isToday: isCurrentMonth && (i === today.getDate()),
        fullDate: new Date(year, month - 1, i)
      });
    }

    this.setData({
      currentYear: year,
      currentMonth: month,
      blankDays,
      daysInMonth,
      totalDays: daysCount,
      isLoading: true 
    });

    try {
      const commonParams = { year, month };
      if (currentProjectId !== 'all') {
        commonParams.projectId = currentProjectId;
      }

      const [statsRes, heatmapRes] = await Promise.all([
        app.request({
          url: '/api/checkin/record/month-summary',
          method: 'GET',
          data: commonParams
        }),
        app.request({
          url: '/api/checkin/record/month-heatmap',
          method: 'GET',
          data: commonParams
        })
      ]);

      console.log('✅ 日历数据加载成功', { statsRes, heatmapRes });

      const { streak, completedDays } = statsRes || { streak: 0, completedDays: 0 };
      const percentage = daysCount > 0 ? Math.round((completedDays / daysCount) * 100) : 0;

      const heatMap = heatmapRes || {};
      
      const updatedDays = daysInMonth.map(item => {
        const level = heatMap[item.date] || 0;
        return { ...item, level };
      });

      this.setData({
        daysInMonth: updatedDays,
        streak,
        completedDays,
        percentage,
        ringRotate: percentage * 3.6,
        isLoading: false,
        heatmapCache: { ...this.data.heatmapCache, [cacheKey]: heatMap }
      });

    } catch (err) {
      console.error('加载日历数据失败', err);
      this.setData({ isLoading: false });
      wx.showToast({ title: '数据加载失败', icon: 'none' });
    }
  },

  /**
   * ✅ 交互：打开挑战选择弹窗
   */
  openProjectModal() {
    this.setData({ 
      showProjectModal: true,
      searchKeyword: '' // 打开时重置搜索
    });
    this.updateDisplayList(); // 重置过滤列表
  },

  /**
   * ✅ 交互：关闭弹窗
   */
  closeProjectModal() {
    this.setData({ showProjectModal: false });
  },

  /**
   * ✅ 交互：搜索输入
   */
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value });
    this.updateDisplayList(); // 实时重新计算列表
  },

  /**
   * ✅ 交互：选择挑战
   */
  async onProjectSelect(e) {
    const { id, name } = e.currentTarget.dataset;
    
    if (id === this.data.currentProjectId) {
      this.closeProjectModal();
      return;
    }

    wx.showLoading({ title: '切换挑战中...', mask: true });

    this.setData({
      currentProjectId: id,
      currentProjectName: name,
      selectedDate: null, // 切换挑战时关闭详情面板
      selectedData: []
    });

    if (this.data.showProjectModal) {
      this.closeProjectModal();
    }

    this.updateDisplayList();

    const now = new Date(this.data.currentYear, this.data.currentMonth - 1, 1);
     this.initCalendar(now);
    
    wx.hideLoading();
  },

  /**
   * 切换上个月
   */
  prevMonth() {
    let m = this.data.currentMonth - 1;
    let y = this.data.currentYear;
    if (m === 0) { m = 12; y--; }
    this.closeDetail();
    this.initCalendar(new Date(y, m - 1, 1));
  },

  /**
   * 切换下个月
   */
  nextMonth() {
    let m = this.data.currentMonth + 1;
    let y = this.data.currentYear;
    if (m === 13) { m = 1; y++; }
    
    const now = new Date();
    if (y > now.getFullYear() || (y === now.getFullYear() && m > now.getMonth() + 1)) {
      wx.showToast({ title: '未来还没有发生哦', icon: 'none' });
      return;
    }

    this.closeDetail();
    this.initCalendar(new Date(y, m - 1, 1));
  },

  /**
   * 点击日期格子 - 查看详情
   */
  async onDayClick(e) {
    const { date, level } = e.currentTarget.dataset;
    const { currentProjectId, currentProjectName } = this.data;

    if (level === 0) {
      this.setData({
        selectedDate: date,
        selectedData: [],
        isLoading: false
      });
      return;
    }

    this.setData({
      selectedDate: date,
      selectedData: [],
      isLoading: true
    });

    try {
      const params = { date: date };
      if (currentProjectId !== 'all') {
        params.projectId = currentProjectId;
      }

      const res = await app.request({
        url: '/api/checkin/record/day-detail',
        method: 'GET',
        data: params
      });

      console.log('✅ 日期详情加载成功', res);

      let formattedData = [];
      
      if (Array.isArray(res)) {
        formattedData = res.map(item => {
          const icon = item.iconKey ? (app.globalData?.iconDict?.[item.iconKey] || '✨') : '✨';
          if (currentProjectId !== 'all') {
             return {
               id: item.id || currentProjectId,
               name: item.projectName || currentProjectName,
               value: `已完成 (${item.checkinValue}${item.unit || ''})`,
               isJoined: item.isJoined // ✅ 增加这个字段
             };
          }
          return {
            id: item.id,
            name: `${icon} ${item.projectName || '项目'}`,
            value: `${item.checkinValue}${item.unit || ''}`,
            isJoined: item.isJoined // ✅ 增加这个字段
          };
        });
      }

      this.setData({
        selectedData: formattedData,
        isLoading: false
      });

    } catch (err) {
      console.error('加载详情失败', err);
      this.setData({ isLoading: false });
      wx.showToast({ title: '加载详情失败', icon: 'none' });
    }
  },

  closeDetail() {
    this.setData({ 
      selectedDate: null,
      selectedData: []
    });
  },

  /**
   * 下拉刷新
   */
  async onPullDownRefresh() {
    console.log('🔄 下拉刷新日历');
    
    try {
      // 重新加载挑战列表
      await this.initProjectList();
      
      // 重新加载当前月份的日历数据
      const now = new Date(this.data.currentYear, this.data.currentMonth - 1, 1);
      await this.initCalendar(now);
      
      wx.showToast({
        title: '刷新成功',
        icon: 'success',
        duration: 1500
      });
    } catch (err) {
      console.error('刷新失败', err);
      wx.showToast({
        title: '刷新失败',
        icon: 'none'
      });
    } finally {
      wx.stopPullDownRefresh();
    }
  }
});