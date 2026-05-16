// pages/profile/overview/overview.js

Page({
  data: {
    summaryStats: {
      currentStreak: 12,
      totalChallenges: 8,
      totalCheckins: 256,
      avgDailyCheckins: 0.8
    },
    // 折线图数据
    trendData: [
      { date: '03-01', checkins: 1 },
      { date: '03-02', checkins: 0 },
      { date: '03-03', checkins: 2 },
      { date: '03-04', checkins: 1 },
      { date: '03-05', checkins: 1 },
      { date: '03-06', checkins: 3 },
      { date: '03-07', checkins: 2 },
      { date: '03-08', checkins: 1 },
      { date: '03-09', checkins: 2 },
      { date: '03-10', checkins: 1 },
      { date: '03-11', checkins: 1 },
      { date: '03-12', checkins: 0 },
      { date: '03-13', checkins: 2 },
      { date: '03-14', checkins: 3 },
      { date: '03-15', checkins: 2 },
      { date: '03-16', checkins: 2 },
      { date: '03-17', checkins: 1 },
      { date: '03-18', checkins: 1 },
      { date: '03-19', checkins: 0 },
      { date: '03-20', checkins: 1 },
      { date: '03-21', checkins: 2 },
      { date: '03-22', checkins: 3 },
      { date: '03-23', checkins: 2 },
      { date: '03-24', checkins: 1 },
      { date: '03-25', checkins: 1 },
      { date: '03-26', checkins: 2 },
      { date: '03-27', checkins: 1 },
      { date: '03-28', checkins: 2 },
      { date: '03-29', checkins: 1 },
      { date: '03-30', checkins: 1 },
      { date: '03-31', checkins: 0 },
    ],
    insight: {
      trendText: '近30天趋势：稳步上升'
    },
    highlights: {
      longestStreak: { count: 7, period: '3月1日-7日' },
      highestSingleDay: { count: 3, date: '3月15日' },
      fastestGrowing: { challengeName: '晨跑', growthRate: '+30%' }
    },
    // 饼图数据
    distributionData: [
      { value: 40, name: '运动类', itemStyle: { color: '#5AD8A6' } },
      { value: 30, name: '学习类', itemStyle: { color: '#5B8FF9' } },
      { value: 30, name: '生活类', itemStyle: { color: '#F6BD16' } }
    ],
    insights: {
      mostActiveTime: '早晨 6-8点',
      easiestToAbandon: '早起',
      suggestion: '尝试将晨跑和早起结合'
    },
    // 为 ec-canvas 组件准备的初始化配置
    ecTrend: {},
    ecDistribution: {}
  },

  onReady() {
    // 在页面渲染完成后，将页面实例赋值给 data 中的对象
    // 这样在 onInit 函数内部就可以通过 that 来访问页面的 data
    const pageInstance = this;
    
    this.setData({
      'ecTrend.onInit': function(canvas, width, height, dpr) {
        const myChart = echarts.init(canvas, null, {
          width: width,
          height: height,
          devicePixelRatio: dpr
        });
        canvas.setChart(myChart);

        // 在这里使用 pageInstance 来访问数据
        const option = {
          tooltip: {
            trigger: 'axis',
            formatter: (params) => {
              const param = params[0];
              return `${param.axisValueLabel}<br />${param.marker}${param.seriesName}: ${param.value}次`;
            }
          },
          grid: {
            left: '10%',
            right: '10%',
            bottom: '15%',
            top: '10%'
          },
          xAxis: {
            type: 'category',
            // 使用 pageInstance 访问数据
            data: pageInstance.data.trendData.map(item => item.date),
            boundaryGap: false,
            axisLabel: {
              fontSize: 10
            }
          },
          yAxis: {
            type: 'value',
            minInterval: 1,
          },
          series: [{
            name: '打卡次数',
            // 使用 pageInstance 访问数据
            data: pageInstance.data.trendData.map(item => item.checkins),
            type: 'line',
            smooth: true,
            symbolSize: 6,
            itemStyle: {
              color: '#1890FF',
            },
            areaStyle: {
              opacity: 0.2,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(24, 144, 255, 0.4)' },
                { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
              ])
            },
          }]
        };

        myChart.setOption(option);
        return myChart;
      },
      'ecDistribution.onInit': function(canvas, width, height, dpr) {
        const myChart = echarts.init(canvas, null, {
          width: width,
          height: height,
          devicePixelRatio: dpr
        });
        canvas.setChart(myChart);

        // 在这里使用 pageInstance 访问数据
        const option = {
          tooltip: {
            trigger: 'item',
            formatter: '{a} <br/>{b}: {c}% ({d}%)'
          },
          legend: {
            orient: 'horizontal',
            bottom: '5%',
            textStyle: {
              fontSize: 10
            }
          },
          series: [{
            name: '挑战类型',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 5,
              borderColor: '#fff',
              borderWidth: 1
            },
            label: {
              show: true,
              formatter: '{d}%',
              fontSize: 10
            },
            labelLine: {
              show: true,
              length: 5,
              length2: 5
            },
            // 使用 pageInstance 访问数据
            data: pageInstance.data.distributionData,
          }]
        };

        myChart.setOption(option);
        return myChart;
      }
    });
  },

  goToFullReport() {
    // todo: 跳转到更详细的报告页面
    wx.showToast({
      title: '功能开发中...',
      icon: 'none'
    });
  }
});