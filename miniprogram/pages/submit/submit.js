const { request } = require('../../utils/request');

Page({
  data: {
    serialNo: '',
    customerName: '',
    phone: '',
    address: '',
    faultDesc: '',
    submitting: false
  },

  onLoad(options) {
    if (options.serialNo) {
      this.setData({ serialNo: decodeURIComponent(options.serialNo) });
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  // 表单验证
  validateForm() {
    const { serialNo, customerName, phone, address, faultDesc } = this.data;
    if (!serialNo.trim()) {
      wx.showToast({ title: '请输入串号', icon: 'none' });
      return false;
    }
    if (!customerName.trim()) {
      wx.showToast({ title: '请输入客户名称', icon: 'none' });
      return false;
    }
    if (!phone.trim()) {
      wx.showToast({ title: '请输入联系电话', icon: 'none' });
      return false;
    }
    if (!address.trim()) {
      wx.showToast({ title: '请输入地址', icon: 'none' });
      return false;
    }
    if (!faultDesc.trim()) {
      wx.showToast({ title: '请输入故障描述', icon: 'none' });
      return false;
    }
    return true;
  },

  // 提交保修
  handleSubmit() {
    if (!this.validateForm()) return;
    if (this.data.submitting) return;

    this.setData({ submitting: true });

    const data = {
      serialNo: this.data.serialNo.trim(),
      customerName: this.data.customerName.trim(),
      phone: this.data.phone.trim(),
      address: this.data.address.trim(),
      faultDesc: this.data.faultDesc.trim()
    };

    request({
      url: '/api/warranty/submit',
      method: 'POST',
      data
    }).then(() => {
      wx.showToast({
        title: '提交成功',
        icon: 'success',
        duration: 2000
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch((err) => {
      const msg = (err && err.msg) || '提交失败，请重试';
      wx.showToast({ title: msg, icon: 'none' });
    }).finally(() => {
      this.setData({ submitting: false });
    });
  }
});
