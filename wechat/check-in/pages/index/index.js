const app = getApp();

Page({
  data: {
    todayDate: '',
    streak: 0,
    tasks: [],
    isMockMode: false,
    userAvatar: 'https://via.placeholder.com/60/FFC107/fff?text=🐻',
    userName: '打卡用户',
    greeting: '你好'
  },

  onLoad() {
    const date = new Date();
    const weeks = ['日', '一', '二', '三', '四', '五', '六'];
    const dateStr = `${date.getMonth() + 1}月${date.getDate()}日 星期${weeks[date.getDay()]}`;
    this.setData({ todayDate: dateStr });

    this.setGreeting();
    this.loadUserInfo();
    this.tryFetchRealData();
  },

  /**
   * 根据时间设置问候语
   */
  setGreeting() {
    const hour = new Date().getHours();
    let greeting = '你好';
    
    if (hour >= 5 && hour < 9) {
      greeting = '早安';
    } else if (hour >= 9 && hour < 12) {
      greeting = '上午好';
    } else if (hour >= 12 && hour < 14) {
      greeting = '中午好';
    } else if (hour >= 14 && hour < 18) {
      greeting = '下午好';
    } else if (hour >= 18 && hour < 22) {
      greeting = '晚上好';
    } else {
      greeting = '夜深了';
    }
    
    this.setData({ greeting });
  },

  /**
   * 页面显示时刷新数据
   */
  onShow() {
    if (this.data.todayDate) {
      this.setGreeting();
      this.loadUserInfo();
      this.tryFetchRealData();
    }
  },

  /**
   * 加载用户信息
   */
  async loadUserInfo() {
    try {
      const userInfo = await app.request({
        url: '/api/user/info',
        method: 'GET'
      });

      console.log('✅ 首页用户信息', userInfo);

      this.setData({
        userAvatar: userInfo.avatar || 'https://via.placeholder.com/60/FFC107/fff?text=🐻',
        userName: userInfo.nickName || '打卡用户'
      });

    } catch (err) {
      console.error('加载用户信息失败', err);
    }
  },

  /**
   * 尝试获取真实数据，失败则显示空状态
   */
   async tryFetchRealData() {
    wx.showLoading({ title: '加载中...' });
    try {
      const realData = await app.request({
        url: '/api/checkin/project/today',
        method: 'GET'
      });

      console.log('✅ 接口请求成功，使用真实数据', realData);
      this.setData({ isMockMode: false });
      this.processTasksData(realData);

    } catch (error) {
      console.warn('⚠️ 接口请求失败', error);
      wx.showToast({ title: '加载失败', icon: 'none', duration: 2000 });
      this.setData({ 
        tasks: [],
        streak: 0,
        isMockMode: false 
      });
    } finally {
      wx.hideLoading();
    }
  },

  /**
   * 数据处理核心逻辑：字典映射 + 样式生成
   */
  processTasksData(rawTasks) {
    if (!rawTasks || rawTasks.length === 0) {
      this.setData({ tasks: [], streak: 0 });
      return;
    }

    const formattedTasks = rawTasks.map(item => {
      // 安全获取字典值
      const iconEmoji = app.globalData.iconDict[item.iconKey] || app.globalData.iconDict['default'] || '✨';
      
      let colorHex = app.globalData.colorDict[item.colorKey] || app.globalData.colorDict['default'] || '#999';
      // 兼容处理：如果字典里没带 # 且长度符合 hex，手动加上
      if (colorHex && !colorHex.startsWith('#') && (colorHex.length === 6 || colorHex.length === 3)) {
        colorHex = '#' + colorHex;
      }

      // 获取分类名称
      const categoryInfo = app.globalData.categoryDict[item.category];
      const categoryName = categoryInfo ? categoryInfo.name : '其他';

      return {
        ...item,
        icon: iconEmoji,
        colorHex: colorHex,
        categoryName: categoryName,
        completed: item.completed === 1 || item.completed === true
      };
    });

    // 更新连续天数 (取第一个任务的，实际可由后端单独返回)
    const newStreak = formattedTasks[0]?.currentStreak || 0;

    this.setData({
      tasks: formattedTasks,
      streak: newStreak
    });
    
    console.log('📊 数据渲染完成，任务数:', formattedTasks.length);
  },

  /**
   * 打卡逻辑
   */
   async toggleCheck(e) {
    const id = e.currentTarget.dataset.id;
    const tasks = this.data.tasks;
    const task = tasks.find(t => t.id === id);
    
    if (!task) return;

    // 1. 前端预校验：如果已经完成，直接拦截
    if (task.completed) {
      wx.showToast({ title: '今天已经完成啦！🎉', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '打卡中...' });

    try {
      // 2. 调用后端打卡接口
      await app.request({
        url: '/api/checkin/record/do',
        method: 'POST',
        data: {
          projectId: task.id,
          checkinValue: 1,
          remark: '手动打卡'
        }
      });

      // 3. 打卡成功反馈
      wx.hideLoading();
      wx.vibrateShort({ type: 'medium' });
      
      // 检查是否达成里程碑
      const newStreak = task.currentStreak + 1;
      if (newStreak % 7 === 0) {
        wx.showToast({ 
          title: `🎉 连续 ${newStreak} 天！太棒了！`,
          icon: 'none',
          duration: 2500
        });
      } else {
        wx.showToast({ 
          title: '打卡成功！', 
          icon: 'success',
          duration: 1500
        });
      }

      // 4. 成功后刷新列表，获取最新的 streak 和进度
      await this.tryFetchRealData();

    } catch (err) {
      // 5. 捕获所有错误
      wx.hideLoading();
      console.error('打卡失败:', err.message);
      
      wx.showToast({ 
        title: err.message || '操作失败，请重试', 
        icon: 'none',
        duration: 2000
      });
    }
  },

  goToSquare() {
    wx.navigateTo({
      url: '/pages/square/square',
    });
  },

  createProject() {
    wx.navigateTo({
      url: '/pages/create/create',
    });
  }
});