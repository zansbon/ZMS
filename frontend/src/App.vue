<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  width: 100%;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif, "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol", "Noto Color Emoji";
  font-size: 14px;
  line-height: 1.5715;
  color: #333;
  background-color: #f0f2f5;
}

#app {
  min-height: 100vh;
}

/* 操作列按钮不换行 */
.el-table .el-button + .el-button { margin-left: 4px; }
.el-table-fixed-column--right .cell { white-space: nowrap; }

/* 移动端全局边距缩小 */
@media (max-width: 768px) {
  /* 所有页面容器统一边距 */
  [class*="-container"],
  [class*="-page"],
  .page-container {
    padding: 10px 5px !important;
  }
  .el-main {
    padding: 0 !important;
  }
  .el-tabs--border-card {
    border: none;
    box-shadow: none;
  }
  .el-tabs--border-card > .el-tabs__content {
    padding: 4px 0 !important;
  }
  .el-tabs--border-card > .el-tabs__header {
    background-color: #fff;
    margin-bottom: 0 !important;
  }
  .el-tabs--border-card > .el-tabs__header .el-tabs__item {
    font-size: 13px;
    padding: 0 8px;
    height: 34px;
    line-height: 34px;
  }
  .el-card {
    border-radius: 4px;
  }
  .el-card__body {
    padding: 8px !important;
  }
  .action-bar,
  [class*="action-bar"],
  [class*="search-bar"] {
    flex-wrap: wrap;
    gap: 4px;
    margin-bottom: 4px !important;
  }
  .el-table {
    font-size: 12px;
  }
  .el-table .el-table__cell {
    padding: 4px 0 !important;
  }
  .el-dialog {
    width: 95% !important;
    max-width: 95% !important;
  }
}
</style>
