Page({
  data: {
    serialNo: ''
  },

  // 扫码获取串号
  handleScan() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ['qrCode', 'barCode'],
      success: (res) => {
        this.setData({ serialNo: res.result });
      },
      fail: (err) => {
        if (err.errMsg && !err.errMsg.includes('cancel')) {
          wx.showToast({ title: '扫码失败', icon: 'none' });
        }
      }
    });
  },

  // 串号输入
  onSerialNoInput(e) {
    this.setData({ serialNo: e.detail.value });
  },

  // 查询保修单
  handleQuery() {
    const serialNo = this.data.serialNo.trim();
    if (!serialNo) {
      wx.showToast({ title: '请输入或扫描串号', icon: 'none' });
      return;
    }
    wx.navigateTo({
      url: '/pages/query/query?serialNo=' + encodeURIComponent(serialNo)
    });
  },

  // 跳转提交保修
  handleGoSubmit() {
    const serialNo = this.data.serialNo.trim();
    let url = '/pages/submit/submit';
    if (serialNo) {
      url += '?serialNo=' + encodeURIComponent(serialNo);
    }
    wx.navigateTo({ url });
  }
});
