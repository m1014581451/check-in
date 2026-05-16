const app = getApp();

Page({
  data: {
    currentCat: 'all',
    loading: false,
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    categories: [
      { id: 'all', name: '全部' },
      { id: 1, name: '🏃‍♂️ 健康运动' },
      { id: 2, name: '📚 学习成长' },
      { id: 3, name: '⭐ 生活习惯' },
      { id: 4, name: '💼 工作效率' },
      { id: 5, name: '🎨 创意兴趣' },
      { id: 6, name: '👥 社交关系' }
    ],
    projects: [],
    likingProjects: {}
  },

  onLoad() {
    this.loadProjects();
  },

  /**
   * 页面显示时刷新数据（从详情页返回时触发）
   */
  async onShow() {
    console.log('🏛️ 广场页面显示，检查是否需要刷新');
    
    // 如果已经加载过数据，则重新刷新
    if (this.data.projects.length > 0) {
      try {
        await this.loadProjects(true); // true 表示刷新（重置分页）
        
        console.log('✅ 广场数据已刷新');
      } catch (err) {
        console.error('刷新广场数据失败', err);
      }
    }
  },

  async loadProjects(isRefresh = false) {
    if (this.data.loading) return;

    if (isRefresh) {
      this.setData({
        pageNum: 1,
        projects: [],
        hasMore: true
      });
    }

    this.setData({ loading: true });

    try {
      const params = {
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize
      };

      if (this.data.currentCat !== 'all') {
        params.category = this.data.currentCat;
      }

      const result = await app.request({
        url: '/api/checkin/project/public',
        method: 'GET',
        data: params
      });

      console.log('✅ 广场数据', result);

      const newProjects = (result.list || []).map(item => ({
        id: item.projectId,
        categoryId: item.category,
        categoryName: this.getCategoryName(item.category),
        title: item.title,
        description: item.description,
        coverImage: item.coverUrl,
        totalCheckins: item.totalCheckins || 0, // ✅ 改为从后端获取
        participants: item.joinCount || 0,
        isLiked: item.isLiked === 1 || item.isLiked === true,
        likeCount: item.likeCount || 0,
        creatorName: item.creatorName,
        lastActivity: this.formatLastActivity(item.createTime)
      }));

      this.setData({
        projects: isRefresh ? newProjects : [...this.data.projects, ...newProjects],
        pageNum: this.data.pageNum + 1,
        hasMore: newProjects.length >= this.data.pageSize,
        loading: false
      });

    } catch (err) {
      console.error('加载广场数据失败', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
      this.setData({ loading: false });
    }
  },

  getCategoryName(categoryId) {
    const category = app.globalData.categoryDict[categoryId];
    return category ? category.name : '其他';
  },

  formatLastActivity(createTime) {
    if (!createTime) return '最近有人打卡';

    const now = new Date();
    const create = new Date(createTime);
    const diffDays = Math.floor((now - create) / (1000 * 60 * 60 * 24));

    if (diffDays === 0) return '今天创建';
    if (diffDays === 1) return '昨天创建';
    if (diffDays < 7) return `${diffDays}天前创建`;
    if (diffDays < 30) return `${Math.floor(diffDays / 7)}周前创建`;
    return `${Math.floor(diffDays / 30)}个月前创建`;
  },

  switchCategory(e) {
    const id = e.currentTarget.dataset.id;
    this.setData({ currentCat: id });
    this.loadProjects(true);
  },

  navigateToProjectDetail(e) {
    const projectId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/projectDetail/projectDetail?id=${projectId}`,
    });
  },

  async toggleProjectLike(e) {
    const projectId = e.currentTarget.dataset.id;

    if (this.data.likingProjects[projectId]) {
      return;
    }

    const index = this.data.projects.findIndex(p => p.id === projectId);
    if (index === -1) return;

    const project = this.data.projects[index];
    const newIsLiked = !project.isLiked;

    this.setData({
      [`likingProjects[${projectId}]`]: true
    });

    try {
      const result = await app.request({
        url: '/api/checkin/project/like',
        method: 'POST',
        data: { projectId }
      });

      console.log('✅ 点赞结果', result);

      this.setData({
        [`projects[${index}].isLiked`]: result.isLiked,
        [`projects[${index}].likeCount`]: result.likeCount,
        [`likingProjects[${projectId}]`]: false
      });

      wx.showToast({
        title: newIsLiked ? '点赞成功' : '已取消点赞',
        icon: 'success',
        duration: 1500
      });

    } catch (err) {
      console.error('点赞失败', err);
      this.setData({
        [`likingProjects[${projectId}]`]: false
      });
      wx.showToast({ title: err.message || '操作失败', icon: 'none' });
    }
  },

  onReachBottom() {
    if (!this.data.loading && this.data.hasMore) {
      this.loadProjects();
    }
  },

  /**
   * 下拉刷新
   */
  async onPullDownRefresh() {
    console.log('🔄 下拉刷新广场');
    
    try {
      await this.loadProjects(true);
      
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