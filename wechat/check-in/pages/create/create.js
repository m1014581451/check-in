// pages/project/create/create.js
const app = getApp();

Page({
  data: {
    formData: {
      title: '',
      description: '',
      coverUrl: '',
      category: 3, // 默认生活习惯
      frequencyIndex: 0,
      weeklyTimesIndex: 0,
      isPublic: 1
    },
    categories: [
      { id: 1, name: '健康运动', icon: '🏃‍♂️' },
      { id: 2, name: '学习成长', icon: '📚' },
      { id: 3, name: '生活习惯', icon: '⭐' },
      { id: 4, name: '工作效率', icon: '💼' },
      { id: 5, name: '创意兴趣', icon: '🎨' },
      { id: 6, name: '社交关系', icon: '👥' }
    ],
    frequencyOptions: ['每天', '每周'],
    weeklyTimesOptions: [1, 2, 3, 4, 5, 6, 7],
    canSubmit: false,
    isEditMode: false, // 是否为编辑模式
    projectId: null // 编辑时的项目ID
  },

  onLoad(options) {
    // 检查是否为编辑模式
    if (options.id) {
      this.setData({
        isEditMode: true,
        projectId: options.id
      });
      this.loadProjectData(options.id);
      wx.setNavigationBarTitle({ title: '编辑挑战' });
    } else {
      this.updateCanSubmitStatus();
    }
  },

  /**
   * 加载项目数据（编辑模式）
   */
  async loadProjectData(projectId) {
    wx.showLoading({ title: '加载中...' });

    try {
      const project = await app.request({
        url: `/api/checkin/project/${projectId}`,
        method: 'GET'
      });

      console.log('✅ 加载项目数据', project);

      // 填充表单数据
      this.setData({
        'formData.title': project.title || '',
        'formData.description': project.description || '',
        'formData.coverUrl': project.coverUrl || '',
        'formData.category': project.category || 3,
        'formData.frequencyIndex': project.frequency === 1 ? 1 : 0,
        'formData.weeklyTimesIndex': Math.min((project.weeklyTimes || 1) - 1, 6),
        'formData.isPublic': project.isPublic !== undefined ? project.isPublic : 1,
        canSubmit: true
      });

    } catch (err) {
      console.error('加载项目数据失败', err);
      wx.showToast({ title: '加载失败', icon: 'none' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    } finally {
      wx.hideLoading();
    }
  },

  onTitleInput(e) {
    this.setData({
      'formData.title': e.detail.value
    });
    this.updateCanSubmitStatus();
  },

  onDescInput(e) {
    this.setData({
      'formData.description': e.detail.value
    });
  },

  chooseCoverImage() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFile = res.tempFiles[0];
        
        // 1. 校验图片大小 (限制 10MB)
        const fileSizeMB = tempFile.size / 1024 / 1024;
        if (fileSizeMB > 10) {
          wx.showToast({
            title: '图片太大啦，请选择 10MB 以内的图片',
            icon: 'none',
            duration: 2000
          });
          return;
        }

        // 显示上传提示
        wx.showLoading({ title: '封面上传中...' });
        
        // 上传图片到 COS
        this.uploadToCOS(tempFile.tempFilePath);
      },
      fail: () => {
        // 用户取消选择时不报错
      }
    });
  },

  /**
   * 上传图片到 COS (兼容 app.js 登录逻辑)
   */
  async uploadToCOS(filePath) {
    // 1. 检查 Token，如果没有则触发登录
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
        url: `${app.globalData.baseUrl}/api/checkin/upload/cover`,
        filePath: filePath,
        name: 'file',
        header: {
          // 2. 手动携带 Token
          'Authorization': app.globalData.token
        },
        success: (res) => {
          wx.hideLoading();
          
          if (res.statusCode === 200) {
            const result = JSON.parse(res.data);
            
            if (result.code === 200) {
              // 上传成功，保存 URL
              this.setData({
                'formData.coverUrl': result.data
              });
              
              wx.showToast({
                title: '封面设置成功',
                icon: 'success'
              });
            } else if (result.code === 401) {
              // ✅ 处理业务层 401：Token 失效
              wx.showToast({ title: '登录已过期，正在重新登录...', icon: 'none' });
              app.reLogin().then(() => {
                wx.showToast({ title: '登录成功，请重新上传', icon: 'none' });
              });
            } else {
              wx.showToast({
                title: result.msg || '上传失败，请重试',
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

  onCategoryChange(e) {
    this.setData({
      'formData.category': parseInt(e.currentTarget.dataset.id)
    });
  },

  onFrequencyChange(e) {
    this.setData({
      'formData.frequencyIndex': parseInt(e.detail.value),
      'formData.weeklyTimesIndex': parseInt(e.detail.value) === 1 && this.data.formData.weeklyTimesIndex === 0 ? 0 : this.data.formData.weeklyTimesIndex
    });
  },

  onWeeklyTimesChange(e) {
    this.setData({
      'formData.weeklyTimesIndex': parseInt(e.detail.value)
    });
  },

  onVisibilityChange(e) {
    this.setData({
      'formData.isPublic': e.detail.value === 'public' ? 1 : 0
    });
  },

  updateCanSubmitStatus() {
    const { title } = this.data.formData;
    this.setData({
      canSubmit: title.trim().length > 0
    });
  },

  async onSubmit(e) {
    // 1. 优化必填项校验提示
    if (!this.data.formData.title.trim()) {
      wx.showToast({
        title: '挑战名称不能为空哦',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({ title: this.data.isEditMode ? '保存中...' : '发布中...' });

    try {
      // 获取当前选中分类的颜色和图标
      const selectedCategory = app.globalData.categoryDict[this.data.formData.category];
      
      const submitData = {
        title: this.data.formData.title,
        description: this.data.formData.description,
        coverUrl: this.data.formData.coverUrl,
        category: this.data.formData.category,
        // ✅ 新增：传递颜色和图标 Key
        colorKey: selectedCategory ? selectedCategory.color : 'blue',
        iconKey: selectedCategory ? selectedCategory.key : 'default',
        isPublic: this.data.formData.isPublic,
        frequency: this.data.formData.frequencyIndex,
        weeklyTimes: this.data.formData.weeklyTimesIndex === 0 ? 1 : this.data.formData.weeklyTimesIndex + 1
      };

      let result;
      if (this.data.isEditMode) {
        // 编辑模式：调用更新接口
        result = await app.request({
          url: '/api/checkin/project/edit',
          method: 'POST',
          data: {
            id: this.data.projectId,
            ...submitData
          }
        });
      } else {
        // 创建模式：调用创建接口
        result = await app.request({
          url: '/api/checkin/project',
          method: 'POST',
          data: submitData
        });
      }

      console.log('✅ 操作成功', result);

      wx.showToast({
        title: this.data.isEditMode ? '保存成功' : '发布成功',
        icon: 'success'
      });

      setTimeout(() => {
        if (this.data.isEditMode) {
          wx.navigateBack();
        } else {
          wx.navigateBack();
        }
      }, 1500);

    } catch (err) {
      console.error('❌ 操作失败', err);
      wx.showToast({
        title: err.message || '操作失败，请稍后再试',
        icon: 'none'
      });
    } finally {
      wx.hideLoading();
    }
  }
});