const app = getApp();

Page({
  data: {
    projectId: '',
    projectInfo: {
      id: '',
      title: '默认项目名',
      description: '这是一个示例项目描述，详细介绍了项目的规则和目标。',
      coverImage: 'https://via.placeholder.com/600x300/4CAF50/fff?text=Project+Cover',
      totalCheckins: 0,
      participants: 0,
      joined: false,
      isLiked: false,
      likeCount: 0
    },
    isCreator: false, // 是否为创建者
    hasRemind: false, // 是否已设置提醒
    remindTime: '', // 提醒时间
    todayActivity: 0,
    leaderboard: [],
  },

  async onLoad(options) {
    this.setData({
      projectId: options.id || ''
    });

    await this.loadProjectDetail();
    await this.loadLeaderboard();
  },

  /**
   * 页面显示时刷新数据（从编辑页返回时触发）
   */
  async onShow() {
    console.log('📋 项目详情页显示，检查是否需要刷新');
    
    // 如果已经加载过数据，则重新刷新
    if (this.data.projectId) {
      try {
        await Promise.all([
          this.loadProjectDetail(),
          this.loadLeaderboard()
        ]);
        
        console.log('✅ 项目详情已刷新');
      } catch (err) {
        console.error('刷新项目详情失败', err);
      }
    }
  },

  async loadProjectDetail() {
    if (!this.data.projectId) {
      wx.showToast({ title: '项目ID无效', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '加载中...' });

    try {
      const project = await app.request({
        url: `/api/checkin/project/${this.data.projectId}`,
        method: 'GET'
      });

      console.log('✅ 项目详情', project);

      const userId = app.globalData.userId;
      const isCreator = project.creatorId == userId;

      let joined = isCreator;
      if (!isCreator) {
        try {
          const myProjects = await app.request({
            url: '/api/checkin/project/my-list',
            method: 'GET'
          });
          joined = myProjects.some(p => p.id == this.data.projectId);
        } catch (e) {
          console.error('检查加入状态失败', e);
        }
      }

      // 查询是否已设置提醒
      let hasRemind = false;
      let remindTime = '';
      try {
        const reminds = await app.request({
          url: '/api/checkin/remind/list',
          method: 'GET'
        });
        
        const projectRemind = reminds.find(r => r.projectId == this.data.projectId);
        if (projectRemind) {
          hasRemind = true;
          remindTime = projectRemind.remindTime;
        }
      } catch (e) {
        console.error('查询提醒状态失败', e);
      }

      this.setData({
        isCreator: isCreator,
        hasRemind: hasRemind,
        remindTime: remindTime,
        projectInfo: {
          id: project.id,
          title: project.title,
          description: project.description,
          coverImage: project.coverUrl || project.coverImage,
          totalCheckins: project.totalCheckins || 0,
          participants: project.participants || 0,
          joined: joined,
          isLiked: project.isLiked || false,
          likeCount: project.likeCount || 0
        },
        todayActivity: project.todayCheckinCount || 0
      });

    } catch (err) {
      console.error('加载项目详情失败', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
    } finally {
      wx.hideLoading();
    }
  },

  async loadLeaderboard() {
    if (!this.data.projectId) return;

    try {
      const leaderboard = await app.request({
        url: `/api/checkin/project/${this.data.projectId}/leaderboard`,
        method: 'GET',
        data: { limit: 10 }
      });

      console.log('✅ 排行榜', leaderboard);

      this.setData({
        leaderboard: leaderboard || []
      });

    } catch (err) {
      console.error('加载排行榜失败', err);
    }
  },

  async joinProject() {
    if (this.data.projectInfo.joined) {
      wx.showModal({
        title: '确认退出',
        content: `确定要退出 "${this.data.projectInfo.title}" 吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await app.request({
                url: '/api/checkin/project/quit',
                method: 'POST',
                data: { projectId: this.data.projectId }
              });

              this.setData({
                'projectInfo.joined': false
              });

              wx.showToast({ title: '已退出', icon: 'success' });
              await this.loadLeaderboard();

            } catch (err) {
              console.error('退出失败', err);
              wx.showToast({ title: err.message || '退出失败', icon: 'none' });
            }
          }
        }
      });
    } else {
      try {
        await app.request({
          url: '/api/checkin/join',
          method: 'POST',
          data: { projectId: this.data.projectId }
        });

        this.setData({
          'projectInfo.joined': true
        });

        wx.showToast({ title: '加入成功', icon: 'success' });
        await this.loadLeaderboard();

      } catch (err) {
        console.error('加入失败', err);
        wx.showToast({ title: err.message || '加入失败', icon: 'none' });
      }
    }
  },

  async toggleLike() {
    try {
      const result = await app.request({
        url: '/api/checkin/project/like',
        method: 'POST',
        data: { projectId: this.data.projectId }
      });

      console.log('✅ 点赞结果', result);

      this.setData({
        'projectInfo.isLiked': result.isLiked,
        'projectInfo.likeCount': result.likeCount
      });

      wx.showToast({
        title: result.isLiked ? '点赞成功' : '已取消点赞',
        icon: 'success',
        duration: 1500
      });

    } catch (err) {
      console.error('点赞失败', err);
      wx.showToast({ title: err.message || '操作失败', icon: 'none' });
    }
  },

  onShareAppMessage: function () {
    const projectName = this.data.projectInfo.title || '一个有趣的打卡项目';

    return {
      title: `我在参加「${projectName}」，一起来挑战吧！`,
      path: `/pages/projectDetail/projectDetail?id=${this.data.projectId}`,
      imageUrl: this.data.projectInfo.coverUrl
    };
  },

  shareProject: function() {
    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    });

    wx.showToast({
      title: '请点击右上角分享',
      icon: 'none',
      duration: 2000
    });
  },

  goToMyCalendar() {
    wx.navigateTo({
      url: '/pages/calendar/calendar',
    });
  },

  /**
   * 编辑项目（仅创建者）
   */
  editProject() {
    wx.navigateTo({
      url: `/pages/create/create?id=${this.data.projectId}`,
    });
  },

  /**
   * 删除项目（仅创建者）
   */
  deleteProject() {
    wx.showModal({
      title: '确认删除',
      content: '删除后无法恢复，确定要删除吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: '/api/checkin/project/delete',
              method: 'POST',
              data: { projectId: this.data.projectId }
            });

            wx.showToast({
              title: '删除成功',
              icon: 'success'
            });

            setTimeout(() => {
              wx.navigateBack();
            }, 1500);

          } catch (err) {
            console.error('删除项目失败', err);
            wx.showToast({ title: err.message || '删除失败', icon: 'none' });
          }
        }
      }
    });
  },

  /**
   * 设置提醒
   */
  async setRemind() {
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
              content: '需要授权订阅消息才能接收提醒，您可以在设置中重新授权',
              showCancel: false
            });
            return;
          }
          
          await app.request({
            url: '/api/checkin/remind/set',
            method: 'POST',
            data: {
              projectId: this.data.projectId,
              remindTime: remindTime,
              enabled: true
            }
          });

          this.setData({
            hasRemind: true,
            remindTime: remindTime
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

  /**
   * 取消提醒
   */
  async cancelRemind() {
    wx.showModal({
      title: '确认取消',
      content: '确定要取消提醒吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: '/api/checkin/remind/cancel',
              method: 'POST',
              data: { projectId: this.data.projectId }
            });

            this.setData({
              hasRemind: false,
              remindTime: ''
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
   * 下拉刷新
   */
  async onPullDownRefresh() {
    console.log('🔄 下拉刷新项目详情');
    
    try {
      // 重新加载项目详情和排行榜
      await Promise.all([
        this.loadProjectDetail(),
        this.loadLeaderboard()
      ]);
      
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