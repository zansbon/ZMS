const withdraw = async (row) => {
  try {
    await ElMessageBox.confirm('确定要回撤该报账吗？', '确认回撤', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: `/expense/delete/${row.id}`, method: 'delete' })
    ElMessage.success('回撤成功')
    loadMyList()
    loadPendingList()
    loadAllList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('回撤失败')
    }
  }
}
