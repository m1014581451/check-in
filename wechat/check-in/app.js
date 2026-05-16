// app.js
App({
  globalData: {
    // --- 基础配置 ---
    baseUrl: 'https://sjza.site', // 请确保真机调试时 IP 可访问
    token: '',
    userId: '',
    openid: '',
    isLogin: false,
    isLoggingIn: false,
    isRefreshingToken: false, // 【新增】防止重复刷新 Token
    
    // 用于缓存当前的登录 Promise，防止重复登录
    loginPromise: null,
    requestQueue: [], // 【新增】用来暂存还没发出去的请求

    // --- 全局字典映射 ---
    iconDict: {
      sport: '🏃', study: '📖', read: '📚', mind: '🧘',
      water: '💧', sleep: '🌙', code: '💻', music: '🎵',
      cook: '🍳', default: '✨'
    },
    colorDict: {
      orange: '#FF9800', blue: '#2196F3', green: '#4CAF50',
      purple: '#9C27B0', red: '#F44336', teal: '#009688',
      default: '#999999'
    },
    
    // --- 分类字典（6大场景）---
    categoryDict: {
      1: { name: '健康运动', icon: '🏃‍♂️', key: 'health', color: 'orange' },
      2: { name: '学习成长', icon: '📚', key: 'study', color: 'blue' },
      3: { name: '生活习惯', icon: '⭐', key: 'life', color: 'green' },
      4: { name: '工作效率', icon: '💼', key: 'work', color: 'purple' },
      5: { name: '创意兴趣', icon: '🎨', key: 'creative', color: 'red' },
      6: { name: '社交关系', icon: '👥', key: 'social', color: 'teal' }
    }
  },

  /**
   * 小程序初始化
   */
  onLaunch(options) {
    console.log('App Launch');
    
    // 1. 尝试从缓存恢复登录状态
    const cachedToken = wx.getStorageSync('token');
    const cachedUserId = wx.getStorageSync('userId');

    if (cachedToken && cachedUserId) {
      this.globalData.token = cachedToken;
      this.globalData.userId = cachedUserId;

      // 2. 检查 Token 是否有效
      if (this.isTokenExpired(cachedToken)) {
        console.log('⚠️ 缓存 Token 已过期，执行静默重新登录...');
        this.globalData.isLogin = false;
        // 触发重新登录，但不阻塞后续非关键逻辑（视业务需求而定）
        this.reLogin()
          .then(() => {
            console.log('✅ 静默登录成功，处理等待队列');
            this._flushQueue();
          })
          .catch(err => {
            console.error('❌ 静默登录失败', err);
            this._flushQueue(true);
          });
      } else {
        this.globalData.isLogin = true;
        console.log('✅ 登录状态有效 (Token 未过期)');
      }
    } else {
      // 3. 无缓存，执行首次登录
      console.log('ℹ️ 无缓存数据，执行首次登录...');
      this.wechatLogin()
        .then(() => {
          console.log('✅ 首次登录成功，处理等待队列');
          this._flushQueue();
        })
        .catch(err => {
          console.error('❌ 首次登录失败', err);
          this._flushQueue(true);
        });
    }
  },

  /**
   * 判断 Token 是否过期 (JWT 解析)
   */
  isTokenExpired(token) {
    if (!token) return true;
    try {
      const parts = token.split('.');
      if (parts.length !== 3) throw new Error('Invalid JWT');

      let payload = parts[1];
      // 修复 Base64 URL Safe 编码
      payload = payload.replace(/-/g, '+').replace(/_/g, '/');
      // 补全 Padding
      while (payload.length % 4) payload += '=';

      const decodedBuffer = wx.base64ToArrayBuffer(payload);
      const decodedString = String.fromCharCode.apply(null, new Uint8Array(decodedBuffer));
      const payloadObj = JSON.parse(decodedString);

      const exp = payloadObj.exp; // 过期时间戳 (秒)
      if (!exp) return true;

      const now = Math.floor(Date.now() / 1000);
      const buffer = 60; // 提前 60 秒视为过期

      return exp < (now + buffer);
    } catch (e) {
      console.warn('Token 解析异常，视为过期:', e.message);
      return true;
    }
  },

/**
   * 全局统一请求封装 (带智能拦截与队列)
   */
request(options) {
  return new Promise((resolve, reject) => {
    const url = `${this.globalData.baseUrl}${options.url}`;

    // 【核心逻辑】如果没 Token 且不是登录接口，先别发，加入队列
    if (!this.globalData.token && options.url !== '/login/wechat') {
      console.log('⏸️ 拦截请求：Token 缺失，加入等待队列');
      // 把 resolve 和 reject 也存起来，等登录成功后再执行
      this.globalData.requestQueue.push({ options, resolve, reject });
      
      // 【关键修复】使用 wechatLogin() 内部的单例机制，而不是外部判断
      // 这样无论多少个请求同时进来，都只会触发一次登录
      if (!this.globalData.loginPromise) {
        console.log('🔑 触发登录流程');
        // 注意：这里不需要绑定 then/catch，因为 onLaunch 或其他地方已经绑定了
        this.wechatLogin();
      } else {
        console.log('⏳ 登录已在进行中，等待完成...');
      }
      return; // 【关键】这里直接 return，不执行下面的 wx.request
    }

    // 【正常发送请求】
    wx.request({
      url: url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'content-type': 'application/json',
        'Authorization': this.globalData.token ? `${this.globalData.token}` : ''
      },
      success: (res) => {
        // 1️⃣ 第一层：判断 HTTP 状态码
        if (res.statusCode !== 200) {
          console.error(`❌ HTTP 请求失败 [${res.statusCode}]:`, res.errMsg);
          reject(new Error(`网络请求失败 (${res.statusCode})`));
          return;
        }

        // 2️⃣ 第二层：判断业务状态码 (data.code)
        const { code, msg, data } = res.data;

        if (code === 200) {
          // ✅ 业务成功，返回 data 字段
          resolve(data);
        } else if (code === 401) {
          // 🔑 Token 失效，自动重新登录
          console.log('⚠️ Token 失效 (401)，尝试重新登录...');
          
          // 防止重复刷新 Token
          if (this.globalData.isRefreshingToken) {
            console.log('⏳ Token 刷新中，等待完成...');
            return;
          }
          
          this.globalData.isRefreshingToken = true;
          
          this.reLogin()
            .then(() => {
              console.log('✅ Token 刷新成功，重试原请求');
              this.globalData.isRefreshingToken = false;
              // 重新发起原请求
              this.request(options).then(resolve).catch(reject);
            })
            .catch((err) => {
              console.error('❌ Token 刷新失败', err);
              this.globalData.isRefreshingToken = false;
              reject(new Error('登录已过期，请重新进入小程序'));
            });
        } else {
          // ❌ 其他业务错误（如 400, 500 等），直接 reject
          console.warn(`⚠️ 业务请求失败 [${code}]:`, msg);
          reject(new Error(msg || '请求失败'));
        }
      },
      fail: (err) => {
        // 网络层面的失败（超时、断网等）
        console.error('❌ 网络请求异常:', err);
        reject(new Error('网络连接失败，请检查网络'));
      }
    });
  });
},

/**
 * 【新增】清空队列：登录成功后，把攒着的请求都发出去
 * @param {Boolean} isLoginFailed - 是否登录失败
 */
_flushQueue(isLoginFailed = false) {
  const queue = this.globalData.requestQueue;
  if (queue.length === 0) return;

  if (isLoginFailed) {
    console.warn(`⚠️ 登录失败，清空队列中 ${queue.length} 个请求`);
    // 登录失败，拒绝所有队列中的请求
    queue.forEach(({ reject }) => {
      reject(new Error('登录失败，请重试'));
    });
    this.globalData.requestQueue = [];
    return;
  }

  console.log(`🚀 登录成功，释放队列中 ${queue.length} 个请求`);
  
  // 遍历队列，重新发起请求
  queue.forEach(({ options, resolve, reject }) => {
    // 再次调用 request，这次因为有 Token 了，就会真正发送 wx.request
    this.request(options).then(resolve).catch(reject);
  });
  
  // 清空队列
  this.globalData.requestQueue = [];
},

  /**
   * 微信登录核心 (单例模式，防止并发重复请求)
   */
  wechatLogin() {
    // 【关键修复】如果已经有登录 Promise，直接返回（无论 isLoggingIn 是什么状态）
    if (this.globalData.loginPromise) {
      console.log('⏳ 登录进行中，复用现有 Promise');
      return this.globalData.loginPromise;
    }

    // 【关键修复】立即创建 Promise 并赋值，防止竞态条件
    this.globalData.isLoggingIn = true;
    this.globalData.loginPromise = new Promise((resolve, reject) => {
      wx.login({
        success: (loginRes) => {
          if (!loginRes.code) {
            console.error('❌ 获取 Code 失败');
            this._resetLoginState();
            reject('获取 Code 失败');
            return;
          }

          console.log('📤 发送登录请求到后端...');
          wx.request({
            url: `${this.globalData.baseUrl}/login/wechat`,
            method: 'POST',
            data: { code: loginRes.code },
            success: (res) => {
              // 兼容后端不同成功码 (200 或 0)
              const isSuccess = res.data.code;
              
              if (isSuccess) {
                const { token, id: userId } = res.data.data;
                this._saveLoginInfo(token, userId);
                console.log('✅ 登录成功');
                
                // 【关键修复】登录成功后才重置状态，但保留 loginPromise 一段时间
                this.globalData.isLoggingIn = false;
                // 注意：不清空 loginPromise，让它自然被 GC 回收
                
                resolve({ token, userId });
              } else {
                const msg = res?.data?.msg || '登录失败';
                console.error('❌ 登录失败:', msg);
                wx.showToast({ title: msg, icon: 'none' });
                
                this._resetLoginState();
                reject(msg);
              }
            },
            fail: (err) => {
              console.error('❌ 登录接口网络失败', err);
              this._resetLoginState();
              reject('网络连接失败');
            }
          });
        },
        fail: (err) => {
          console.error('❌ 微信授权失败', err);
          this._resetLoginState();
          reject('微信授权失败');
        }
      });
    });

    return this.globalData.loginPromise;
  },

  /**
   * 重新登录 (清除旧状态后登录)
   */
  reLogin() {
    console.log('🔄 执行重新登录流程');
    wx.removeStorageSync('token');
    wx.removeStorageSync('userId');
    
    // 【关键修复】完全重置状态
    this.globalData.token = '';
    this.globalData.userId = '';
    this.globalData.isLogin = false;
    this.globalData.isLoggingIn = false;
    this.globalData.isRefreshingToken = false; // 【新增】重置刷新标志
    this.globalData.loginPromise = null;
    this.globalData.requestQueue = []; // 清空旧队列
    
    return this.wechatLogin();
  },

  /**
   * ✅ 新增：请求订阅消息授权
   */
  requestSubscribeMessage(tmplIds) {
    return new Promise((resolve, reject) => {
      wx.requestSubscribeMessage({
        tmplIds: tmplIds,
        success: (res) => {
          console.log('订阅消息授权结果', res);
          
          let allAccepted = true;
          tmplIds.forEach(id => {
            if (res[id] !== 'accept') {
              allAccepted = false;
            }
          });
          
          resolve(allAccepted);
        },
        fail: (err) => {
          console.error('订阅授权失败', err);
          reject(err);
        }
      });
    });
  },

  // --- 内部辅助方法 ---

  _saveLoginInfo(token, userId) {
    this.globalData.token = token;
    this.globalData.userId = userId;
    this.globalData.isLogin = true;
    wx.setStorageSync('token', token);
    wx.setStorageSync('userId', userId);
    console.log('✅ 登录信息已保存');
  },

  _resetLoginState() {
    this.globalData.isLoggingIn = false;
    this.globalData.loginPromise = null;
    console.log('🔄 登录状态已重置');
  }
});