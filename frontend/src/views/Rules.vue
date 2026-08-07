<template>
  <div class="rules-container">
    <table class="rules-table">
      <!-- 员工准则：3行 x 2列 -->
      <tr>
        <td class="module-title purple" rowspan="3">
          <div class="title-inner">员工准则</div>
        </td>
        <td class="rule-item">
          <div class="dual-row">
            <div class="dual-cell"><span class="num np">1</span>不准从事违反国家法律、法规的任何事物。</div>
            <div class="dual-cell"><span class="num np">2</span>不准使用上班时间/办公室/公司电脑/公司手机从事与公司无关项目的事物。</div>
          </div>
        </td>
      </tr>
      <tr>
        <td class="rule-item">
          <div class="dual-row">
            <div class="dual-cell"><span class="num np">3</span>不准泄露公司秘密（包含公司项目信息、公司经营信息、公司股东信息）</div>
            <div class="dual-cell"><span class="num np">4</span>须遵守公司考勤制度，有事需要请假。</div>
          </div>
        </td>
      </tr>
      <tr>
        <td class="rule-item">
          <div class="dual-row">
            <div class="dual-cell"><span class="num np">5</span>须认真对待上级交办事物，及时完成任务，及时汇报。</div>
            <div class="dual-cell"><span class="num np">6</span>须共同维持好公司秩序。</div>
          </div>
        </td>
      </tr>

      <!-- 环境 -->
      <tr>
        <td class="module-title blue">
          <div class="title-inner">环境</div>
        </td>
        <td class="rule-item">上下班及时打扫公司卫生，使办公环境处于整洁状态。</td>
      </tr>

      <!-- 上班时间 -->
      <tr>
        <td class="module-title amber" rowspan="2">
          <div class="title-inner">上班时间</div>
        </td>
        <td class="rule-item time-row">
          <span class="time-label">上午</span>
          <span class="time-value">8:30 - 12:00</span>
        </td>
      </tr>
      <tr>
        <td class="rule-item time-row">
          <span class="time-label">下午</span>
          <span class="time-value">14:00 - 17:30<span class="time-note">（冬令时）</span>、14:30 - 18:00<span class="time-note">（夏令时）</span></span>
        </td>
      </tr>

      <!-- 开票信息 -->
      <tr>
        <td class="module-title teal" rowspan="3">
          <div class="title-inner">开票信息</div>
        </td>
        <td class="rule-item invoice-item">
          <span class="invoice-label">公司名称</span>
          <span>泉州市中茂信息科技有限公司</span>
        </td>
      </tr>
      <tr>
        <td class="rule-item invoice-item">
          <span class="invoice-label">统一社会信用代码</span>
          <span class="mono">91350503315411891P</span>
        </td>
      </tr>
      <tr>
        <td class="rule-item invoice-item">
          <span class="invoice-label">地址</span>
          <span>福建省泉州市丰泽区泉州软件园综合楼9楼912室</span>
        </td>
      </tr>

      <!-- 开票注意事项 -->
      <tr>
        <td class="module-title teal" rowspan="3">
          <div class="title-inner">开票<br/>注意事项</div>
        </td>
        <td class="rule-item"><span class="num ng">1</span>采购物品，能开专票开专票，能开普票开普票，最差也要收据</td>
      </tr>
      <tr><td class="rule-item"><span class="num ng">2</span>餐饮开普票，住宿开专票</td></tr>
      <tr><td class="rule-item"><span class="num ng">3</span>快递也可以索发票，滴滴出行发票必须注明乘车人姓名 + 身份证号（2026新规核心要求，无身份信息不能抵）</td></tr>
    </table>
  </div>
</template>

<script setup>
</script>

<style scoped>
.rules-container {
  padding: 10px 20px 20px;
}

.rules-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
  font-size: 14px;
  line-height: 1.9;
  color: #334155;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
}

.rules-table td {
  border-bottom: 1px solid #e2e8f0;
  border-right: 1px solid #e2e8f0;
  padding: 13px 24px;
  vertical-align: middle;
  white-space: nowrap;
}

.rules-table tr:last-child td {
  border-bottom: none;
}

.rules-table td:last-child {
  border-right: none;
}

.module-title {
  width: 76px;
  text-align: center;
  font-weight: 700;
  font-size: 13px;
  letter-spacing: 4px;
  padding: 16px 6px !important;
  white-space: normal;
  border-right: none !important;
  position: relative;
}

.module-title::after {
  content: '';
  position: absolute;
  top: 8px;
  bottom: 8px;
  right: 0;
  width: 3px;
  border-radius: 2px;
}

.title-inner {
  writing-mode: vertical-lr;
  text-orientation: mixed;
  display: inline-block;
}

/* 配色 */
.module-title.purple { background: #f5f3ff; color: #7c3aed; }
.module-title.purple::after { background: #8b5cf6; }

.module-title.blue { background: #eff6ff; color: #2563eb; }
.module-title.blue::after { background: #3b82f6; }

.module-title.amber { background: #fffbeb; color: #b45309; }
.module-title.amber::after { background: #f59e0b; }

.module-title.teal { background: #f0fdfa; color: #0f766e; }
.module-title.teal::after { background: #14b8a6; }

.rule-item {
  background: #fff;
  transition: background 0.12s;
}
.rule-item:hover {
  background: #f8fafc;
}

/* 一行两条 */
.dual-row {
  display: flex;
}
.dual-cell {
  flex: 1 1 50%;
  padding: 2px 14px;
  display: flex;
  align-items: center;
  white-space: normal;
}
.dual-cell + .dual-cell {
  border-left: 1px dashed #e2e8f0;
}

/* 序号 */
.num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 22px;
  height: 22px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  margin-right: 10px;
  flex-shrink: 0;
}
.num.np { background: #ede9fe; color: #7c3aed; }
.num.ng { background: #ccfbf1; color: #0f766e; }

/* 上班时间 */
.time-row {
  display: flex;
  align-items: center;
  gap: 14px;
}
.time-label {
  display: inline-block;
  background: #fef3c7;
  padding: 2px 16px;
  border-radius: 6px;
  font-weight: 700;
  font-size: 13px;
  color: #92400e;
  text-align: center;
  border: 1px solid #fde68a;
}
.time-value { font-size: 14px; color: #1e293b; }
.time-note { font-size: 12px; color: #64748b; }

/* 开票信息 */
.invoice-item {
  display: flex;
  align-items: center;
  gap: 20px;
}
.invoice-label {
  min-width: 130px;
  font-weight: 600;
  color: #0f766e;
  font-size: 13px;
  flex-shrink: 0;
}
.mono {
  font-family: 'Consolas', 'Courier New', monospace;
  letter-spacing: 1.5px;
  color: #1e293b;
}
</style>
