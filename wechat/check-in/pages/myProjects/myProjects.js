// pages/myProjects/myProjects.js
const app = getApp();

Page({
  /**
   * 页面的初始数据
   */
  data: {
    currentTab: 'created', // 默认显示"我创建的"
    createdProjects: [],
    joinedProjects: [],
    pageNum: 1,
    pageSize: 20,
    loading: false,
    hasMore: true
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.loadMyProjects(true);
  },

  /**
   * 页面显示时刷新数据（从其他页面返回时触发）
   */
  async onShow() {
    console.log('📝 我的挑战页面显示，检查是否需要刷新');
    
    // 如果已经加载过数据，则重新刷新
    if (this.data.createdProjects.length > 0 || this.data.joinedProjects.length > 0) {
      try {
        await this.loadMyProjects(true); // true 表示刷新
        
        console.log('✅ 我的挑战数据已刷新');
      } catch (err) {
        console.error('刷新我的挑战数据失败', err);
      }
    }
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    this.loadMyProjects(true);
    wx.stopPullDownRefresh();
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    if (!this.data.loading && this.data.hasMore) {
      this.loadMyProjects(false);
    }
  },

  /**
   * 加载我的项目列表
   */
  async loadMyProjects(isRefresh = true) {
    if (this.data.loading) return;

    this.setData({ loading: true });

    try {
      const params = {
        pageNum: isRefresh ? 1 : this.data.pageNum,
        pageSize: this.data.pageSize,
        projectType: this.data.currentTab === 'created' ? 1 : 2 // 1-我创建的，2-我加入的
      };

      const result = await app.request({
        url: '/api/checkin/project/my',
        method: 'POST',
        data: params
      });

      console.log('✅ 我的项目数据', result);

      const newProjects = (result.list || []).map(item => ({
        id: item.projectId,
        name: item.title,
        description: '',
        category: item.category,
        status: item.status,
        creatorId: item.creatorId,
        creatorName: item.creatorName,
        startTime: item.startTime,
        endTime: item.endTime,
        isCheckedToday: item.isCheckedToday === 1,
        totalCheckinCount: item.totalCheckinCount || 0
      }));

      this.setData({
        [this.data.currentTab === 'created' ? 'createdProjects' : 'joinedProjects']: 
          isRefresh ? newProjects : [...this.data[this.data.currentTab === 'created' ? 'createdProjects' : 'joinedProjects'], ...newProjects],
        pageNum: isRefresh ? 2 : this.data.pageNum + 1,
        hasMore: newProjects.length >= this.data.pageSize,
        loading: false
      });

    } catch (err) {
      console.error('加载我的项目失败', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
      this.setData({ loading: false });
    }
  },

  /**
   * 切换标签页
   */
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({
      currentTab: tab,
      pageNum: 1,
      hasMore: true
    });
    this.loadMyProjects(true);
  },

  /**
   * 编辑我创建的项目
   */
  editProject(e) {
    const projectId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/create/create?id=${projectId}`,
    });
  },

  /**
   * 删除我创建的项目
   */
  deleteProject(e) {
    const projectId = e.currentTarget.dataset.id;
    const that = this;
    wx.showModal({
      title: '确认删除',
      content: '删除后无法恢复，确定要删除吗？',
      success(res) {
        if (res.confirm) {
          that.doDeleteProject(projectId);
        }
      }
    });
  },

  /**
   * 执行删除项目
   */
  async doDeleteProject(projectId) {
    try {
      await app.request({
        url: '/api/checkin/project/delete',
        method: 'POST',
        data: { projectId }
      });

      wx.showToast({
        title: '删除成功',
        icon: 'success'
      });

      // 重新加载列表
      this.loadMyProjects(true);

    } catch (err) {
      console.error('删除项目失败', err);
      wx.showToast({ title: err.message || '删除失败', icon: 'none' });
    }
  },

  /**
   * 为我加入的项目设置提醒
   */
  async setRemind(e) {
    const projectId = e.currentTarget.dataset.id;
    const project = this.data.joinedProjects.find(p => p.id === projectId);
    
    if (!project) return;

    // 先查询是否已设置提醒
    let hasRemind = false;
    let currentRemindTime = '';
    
    try {
      const reminds = await app.request({
        url: '/api/checkin/remind/list',
        method: 'GET'
      });
      
      const projectRemind = reminds.find(r => r.projectId === projectId);
      if (projectRemind) {
        hasRemind = true;
        currentRemindTime = projectRemind.remindTime;
      }
    } catch (err) {
      console.error('查询提醒状态失败', err);
    }

    // 如果已设置提醒，显示当前设置并提供修改选项
    if (hasRemind) {
      wx.showActionSheet({
        itemList: [`当前时间: ${currentRemindTime}`, '修改提醒时间', '取消提醒'],
        success: (res) => {
          if (res.tapIndex === 1) {
            this.showRemindTimePicker(projectId, project.name);
          } else if (res.tapIndex === 2) {
            this.cancelRemind(projectId);
          }
        }
      });
    } else {
      // 未设置提醒，直接显示时间选择器
      this.showRemindTimePicker(projectId, project.name);
    }
  },

  /**
   * 显示提醒时间选择器
   */
  showRemindTimePicker(projectId, projectName) {
    // 微信 showActionSheet 最多支持 6 个选项
    const timeOptions = ['08:00', '09:00', '12:00', '18:00', '20:00', '自定义'];
    
    wx.showActionSheet({
      itemList: timeOptions,
      success: (res) => {
        if (res.tapIndex < timeOptions.length - 1) {
          // 选择了预设时间（前5个）
          this.saveRemind(projectId, projectName, timeOptions[res.tapIndex]);
        } else {
          // 选择了"自定义"
          this.showCustomTimePicker(projectId, projectName);
        }
      }
    });
  },

  /**
   * 显示自定义时间输入
   */
  showCustomTimePicker(projectId, projectName) {
    wx.showModal({
      title: '设置提醒时间',
      content: '请输入提醒时间（格式：HH:mm）',
      editable: true,
      placeholderText: '例如：15:30',
      success: (res) => {
        if (res.confirm && res.content) {
          // 验证时间格式
          const timeRegex = /^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$/;
          if (timeRegex.test(res.content)) {
            this.saveRemind(projectId, projectName, res.content);
          } else {
            wx.showToast({
              title: '时间格式错误',
              icon: 'none'
            });
          }
        }
      }
    });
  },

  /**
   * 保存提醒
   */
  async saveRemind(projectId, projectName, remindTime) {
    wx.showLoading({ title: '设置中...' });

    try {
      await app.request({
        url: '/api/checkin/remind/set',
        method: 'POST',
        data: {
          projectId: projectId,
          remindTime: remindTime,
          enabled: true
        }
      });

      wx.showToast({
        title: `已设置 ${remindTime} 提醒`,
        icon: 'success'
      });

    } catch (err) {
      console.error('设置提醒失败', err);
      wx.showToast({
        title: err.message || '设置失败',
        icon: 'none'
      });
    } finally {
      wx.hideLoading();
    }
  },

  /**
   * 取消提醒
   */
  async cancelRemind(projectId) {
    wx.showModal({
      title: '确认取消',
      content: '确定要取消提醒吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: '/api/checkin/remind/cancel',
              method: 'POST',
              data: { projectId }
            });

            wx.showToast({
              title: '已取消提醒',
              icon: 'success'
            });

          } catch (err) {
            console.error('取消提醒失败', err);
            wx.showToast({
              title: err.message || '操作失败',
              icon: 'none'
            });
          }
        }
      }
    });
  },

  /**
   * 退出我加入的项目
   */
  quitProject(e) {
    const projectId = e.currentTarget.dataset.id;
    const project = this.data.joinedProjects.find(p => p.id === projectId);
    
    wx.showModal({
      title: '确认退出',
      content: `确定要退出 "${project?.name || '该项目'}" 吗？退出后将无法继续打卡。`,
      confirmText: '退出',
      confirmColor: '#ff4d4f',
      success: async (res) => {
        if (res.confirm) {
          await this.doQuitProject(projectId);
        }
      }
    });
  },

  /**
   * 执行退出项目
   */
  async doQuitProject(projectId) {
    try {
      await app.request({
        url: '/api/checkin/project/quit',
        method: 'POST',
        data: { projectId }
      });

      wx.showToast({
        title: '已退出',
        icon: 'success'
      });

      // 从列表中移除
      const newJoinedProjects = this.data.joinedProjects.filter(p => p.id !== projectId);
      this.setData({
        joinedProjects: newJoinedProjects
      });

    } catch (err) {
      console.error('退出项目失败', err);
      wx.showToast({ title: err.message || '退出失败', icon: 'none' });
    }
  },

  async showRemindPicker(projectId) {
    const that = this;
    
    wx.showActionSheet({
      itemList: ['07:00', '08:00', '09:00', '18:00', '19:00', '20:00'],
      success: async (res) => {
        const times = ['07:00', '08:00', '09:00', '18:00', '19:00', '20:00'];
        const remindTime = times[res.tapIndex];
        
        wx.showLoading({ title: '设置中...' });

        try {
          const accepted = await app.requestSubscribeMessage(['pYewO75ClZ2iljsd6G3tAFq50L-fr4Wc6ORrndjVVyo']);
          
          if (!accepted) {
            wx.hideLoading();
            wx.showModal({
              title: '提示',
              content: '需要授权订阅消息才能接收提醒',
              showCancel: false
            });
            return;
          }

          await app.request({
            url: '/api/checkin/remind/set',
            method: 'POST',
            data: {
              projectId: projectId,
              remindTime: remindTime,
              enabled: true
            }
          });

          wx.showToast({
            title: `已设置 ${remindTime} 提醒`,
            icon: 'success'
          });

        } catch (err) {
          console.error('设置提醒失败', err);
          wx.showToast({
            title: err.message || '设置失败',
            icon: 'none'
          });
        } finally {
          wx.hideLoading();
        }
      }
    });
  },

});