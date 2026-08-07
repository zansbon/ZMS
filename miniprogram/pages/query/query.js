const { request } = require('../../utils/request');

Page({
  data: {
    serialNo: '',
    list: [],
    loading: false,
    expandedIndex: -1
  },

  onLoad(options) {
    if (options.serialNo) {
      const serialNo = decodeURIComponent(options.serialNo);
      this.setData({ serialNo });
      this.queryWarranty(serialNo);
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    if (this.data.serialNo) {
      this.queryWarranty(this.data.serialNo).then(() => {
        wx.stopPullDownRefresh();
      });
    } else {
      wx.stopPullDownRefresh();
    }
  },

  // 查询保修单
  queryWarranty(serialNo) {
    this.setData({ loading: true, list: [], expandedIndex: -1 });

    return request({
      url: '/api/warranty/query',
      method: 'GET',
      data: { serialNo }
    }).then((res) => {
      const list = (res.data || []).map((item) => ({
        ...item,
        faultDescShort: item.faultDesc ? item.faultDesc.substring(0, 50) + (item.faultDesc.length > 50 ? '...' : '') : ''
      }));
      this.setData({ list });
    }).catch((err) => {
      const msg = (err && err.msg) || '查询失败';
      wx.showToast({ title: msg, icon: 'none' });
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  // 状态样式映射
  getStatusClass(status) {
    const map = {
      '待派单': 'status-pending',
      '处理中': 'status-processing',
      '已返回': 'status-returned',
      '已关闭': 'status-closed'
    };
    return map[status] || 'status-default';
  },

  // 展开/收起卡片
  toggleCard(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({
      expandedIndex: this.data.expandedIndex === index ? -1 : index
    });
  },

  // 格式化时间
  formatTime(dateStr) {
    if (!dateStr) return '';
    return dateStr.replace('T', ' ').substring(0, 19);
  }
});
