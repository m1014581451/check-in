// pages/mine/mine.js
const app = getApp();

Page({
  data: {
    hasUserInfo: true,
    userInfo: {
      avatar: '/images/default_avatar.png', // ✅ 统一改为 avatar
      nickName: '打卡用户',
      signature: '自律给我自由'
    },
    totalDays: 0,
    maxStreak: 0,
    projectCount: 0,
    badges: [
      { id: 1, name: '初出茅庐', emoji: '🌱', locked: false, remaining: 0 },
      { id: 2, name: '持之以恒', emoji: '🔥', locked: false, remaining: 0 },
      { id: 3, name: '早起鸟儿', emoji: '☀️', locked: false, remaining: 0 },
      { id: 4, name: '运动健将', emoji: '🏃', locked: true, remaining: 5 },
      { id: 5, name: '博学多才', emoji: '🎓', locked: true, remaining: 12 },
      { id: 6, name: '黑熊之王', emoji: '👑', locked: true, remaining: 30 }
    ]
  },

  /**
   * 页面加载
   */
  onLoad() {
    this.loadUserInfo();
    this.loadStats();
  },

  /**
   * 页面显示时提示用户完善信息（仅提示一次）
   */
  onShow() {
    const hasShownTip = wx.getStorageSync('mine_tip_shown');
    
    if (!hasShownTip && (this.data.userInfo.avatar.includes('placeholder') || 
        this.data.userInfo.nickName === '打卡用户')) {
      
      wx.showModal({
        title: '完善个人信息',
        content: '点击头像可设置微信头像，点击昵称可修改昵称',
        showCancel: false,
        confirmText: '知道了',
        success: () => {
          wx.setStorageSync('mine_tip_shown', true);
        }
      });
    }
  },

  /**
   * 页面隐藏时保存昵称（防止未触发 blur 事件）
   */
  onHide() {
    this.saveNickname();
  },

  /**
   * ✅ 优化：选择头像回调（完全参照 create.js 风格）
   */
  async onChooseAvatar(e) {
    const { avatarUrl } = e.detail;
    console.log('选择的头像路径:', avatarUrl);

    // 显示上传提示
    wx.showLoading({ title: '头像上传中...' });

    // 调用统一的上传处理方法
    await this.uploadAvatarToCOS(avatarUrl);
  },

  /**
   * ✅ 新增：上传头像到 COS (兼容 app.js 登录逻辑)
   */
  async uploadAvatarToCOS(filePath) {
    // 1. 检查 Token，如果没有则触发静默登录
    if (!app.globalData.token) {
      console.log('⚠️ 上传前检测到未登录，触发静默登录...');
      try {
        await app.wechatLogin();
      } catch (err) {
        wx.hideLoading();
        wx.showToast({ title: '登录失败，请重试', icon: 'none' });
        return;
      }
    }

    try {
      wx.uploadFile({
        url: `${app.globalData.baseUrl}/api/user/upload/avatar`,
        filePath: filePath,
        name: 'file',
        header: {
          // 2. 手动携带 Token
          'Authorization': app.globalData.token
        },
        success: async (res) => {
          wx.hideLoading();
          
          if (res.statusCode === 200) {
            const result = JSON.parse(res.data);
            
            if (result.code === 200) {
              // 上传成功，获取 URL
              const newAvatarUrl = result.data.url;

              // 3. 更新后端用户信息
              try {
                await app.request({
                  url: '/api/user/update-profile',
                  method: 'POST',
                  data: { avatar: newAvatarUrl }
                });

                // 4. 更新本地显示
                this.setData({
                  'userInfo.avatar': newAvatarUrl
                });

                wx.showToast({ title: '头像设置成功', icon: 'success' });
              } catch (err) {
                wx.showToast({ title: '资料更新失败', icon: 'none' });
              }

            } else if (result.code === 401) {
              // ✅ 处理业务层 401：Token 失效
              wx.showToast({ title: '登录已过期，正在重新登录...', icon: 'none' });
              app.reLogin().then(() => {
                wx.showToast({ title: '登录成功，请重新上传', icon: 'none' });
              });
            } else {
              wx.showToast({
                title: result.message || '上传失败，请重试',
                icon: 'none'
              });
            }
          } else {
            wx.showToast({
              title: '网络开小差了，请重试',
              icon: 'none'
            });
          }
        },
        fail: (err) => {
          wx.hideLoading();
          console.error('上传失败', err);
          wx.showToast({
            title: '上传失败，请检查网络',
            icon: 'none'
          });
        }
      });
      
    } catch (err) {
      wx.hideLoading();
      console.error('上传异常', err);
      wx.showToast({
        title: '上传异常',
        icon: 'none'
      });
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

      console.log('✅ 用户信息', userInfo);

      this.setData({
        userInfo: {
          avatar: userInfo.avatar || 'https://via.placeholder.com/140/FFC107/fff?text=🐻',
          nickName: userInfo.nickName || '打卡用户',
          signature: userInfo.signature || '自律给我自由'
        }
      });

    } catch (err) {
      console.error('加载用户信息失败', err);
      wx.showToast({ title: '加载信息失败', icon: 'none' });
    }
  },

  /**
   * 加载用户统计
   */
  async loadStats() {
    try {
      const stats = await app.request({
        url: '/api/user/stats',
        method: 'GET'
      });

      console.log('✅ 用户统计数据', stats);

      this.setData({
        totalDays: stats.totalDays || 0,
        maxStreak: stats.maxStreak || 0,
        projectCount: stats.projectCount || 0
      });

    } catch (err) {
      console.error('加载用户统计失败', err);
      wx.showToast({ title: '加载统计失败', icon: 'none' });
    }
  },

  /**
   * 加载勋章
   */
  async loadBadges() {
    try {
      const badges = await app.request({
        url: '/api/user/badges',
        method: 'GET'
      });

      console.log('✅ 用户勋章', badges);

      this.setData({
        badges
      });

    } catch (err) {
      console.error('加载用户勋章失败', err);
      wx.showToast({ title: '加载勋章失败', icon: 'none' });
    }
  },

  /**
   * 保存用户昵称
   */
  async onNicknameBlur(e) {
    const newNickname = e.detail.value.trim();
    this.pendingNickname = newNickname;
    this.saveNickname();
  },

  /**
   * 执行保存昵称逻辑
   */
  async saveNickname() {
    if (!this.pendingNickname) return;
    
    const newNickname = this.pendingNickname;
    const oldNickname = this.data.userInfo.nickName;
    
    if (!newNickname || newNickname === oldNickname) {
      this.pendingNickname = null;
      return;
    }

    console.log('📝 保存昵称:', newNickname);

    try {
      await app.request({
        url: '/api/user/update-profile',
        method: 'POST',
        data: { nickName: newNickname }
      });

      this.setData({
        'userInfo.nickName': newNickname
      });

      wx.showToast({ title: '昵称修改成功', icon: 'success' });
      this.pendingNickname = null;

    } catch (err) {
      console.error('修改昵称失败', err);
      wx.showToast({ 
        title: err.message || '修改失败，请重试', 
        icon: 'none' 
      });
      
      this.setData({
        'userInfo.nickName': oldNickname
      });
      this.pendingNickname = null;
    }
  },

  navigateTo(e) {
    const url = e.currentTarget.dataset.url;
    wx.navigateTo({ url });
  },

  viewAllBadges() {
    wx.showToast({ title: '查看勋章墙', icon: 'none' });
  },

  showAbout() {
    wx.showModal({
      title: '关于 BearCheck',
      content: '版本 v1.0.0\n让坚持变得像呼吸一样自然。\n© 2026 BearCheck Team',
      showCancel: false
    });
  }
});