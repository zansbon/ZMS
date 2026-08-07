<template>
  <div class="expense-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 我的报账 -->
      <el-tab-pane label="我的报账" name="mine">
        <div style="margin-bottom: 12px">
          <el-button type="primary" size="small" @click="openDialog" v-if="userStore.canAdd('expense')">新增报账</el-button>
        </div>
        <div class="table-wrapper">
        <el-table :data="myList" stripe border size="small" v-loading="loading">
          <el-table-column prop="applicant" label="申请人" width="90" />
          <el-table-column prop="expenseType" label="类别" width="90" />
          <el-table-column prop="amount" label="金额" width="110">
            <template #default="{ row }">
              <span :style="{ color: row.amount < 0 ? '#f56c6c' : '#67c23a' }">¥{{ fmtMoney(row.amount) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="expenseStatus" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.expenseStatus)" size="small">
                {{ getStatusText(row.expenseStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="expenseDescription" label="说明" min-width="100" show-overflow-tooltip />
          <el-table-column label="附件" width="180" align="center">
            <template #default="{ row }">
              <div class="attachment-grid">
                <div class="grid-row">
                  <div class="grid-item" :class="row.invoiceUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl, 'invoice')">
                    <span>票1</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl2, 'invoice')">
                    <span>票2</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl3, 'invoice')">
                    <span>票3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.receiptUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl, 'receipt')">
                    <span>据1</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl2, 'receipt')">
                    <span>据2</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl3, 'receipt')">
                    <span>据3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.paymentUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl, 'payment')">
                    <span>截1</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl2, 'payment')">
                    <span>截2</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl3, 'payment')">
                    <span>截3</span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="expenseDate" label="日期" width="110" />
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button 
                v-if="canEdit(row.expenseStatus)" 
                link type="warning" size="small" @click="withdraw(row)"
              >回撤</el-button>
              <el-button 
                v-if="canDelete(row.expenseStatus)" 
                link type="danger" size="small" @click="del(row)"
              >删除</el-button>
              <el-button 
                v-if="!canEdit(row.expenseStatus) && !canDelete(row.expenseStatus)" 
                link type="primary" size="small" @click="viewDetail(row)"
              >查看</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 待审批（仅管理员可见） -->
      <el-tab-pane name="pending" v-if="isAdmin">
        <template #label>
          <span>待审批</span>
          <el-badge v-if="pendingList.length > 0" :value="pendingList.length" type="danger" style="margin-left: 8px" />
        </template>
        <div class="table-wrapper">
        <el-table :data="pendingList" stripe border size="small" v-loading="loading">
          <el-table-column prop="applicant" label="申请人" width="90" />
          <el-table-column prop="expenseType" label="类别" width="90" />
          <el-table-column prop="amount" label="金额" width="110">
            <template #default="{ row }">¥{{ fmtMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column prop="expenseDescription" label="说明" min-width="150" show-overflow-tooltip />
          <el-table-column label="附件" width="180" align="center">
            <template #default="{ row }">
              <div class="attachment-grid">
                <div class="grid-row">
                  <div class="grid-item" :class="row.invoiceUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl, 'invoice')">
                    <span>票1</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl2, 'invoice')">
                    <span>票2</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl3, 'invoice')">
                    <span>票3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.receiptUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl, 'receipt')">
                    <span>据1</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl2, 'receipt')">
                    <span>据2</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl3, 'receipt')">
                    <span>据3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.paymentUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl, 'payment')">
                    <span>截1</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl2, 'payment')">
                    <span>截2</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl3, 'payment')">
                    <span>截3</span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="expenseDate" label="日期" width="110" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="success" size="small" @click="approve(row, 'APPROVED')">同意</el-button>
              <el-button link type="danger" size="small" @click="approve(row, 'REJECTED')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 全部报账（需权限） -->
      <el-tab-pane label="全部报账" name="all" v-if="userStore.canView('expense-all')">
        <div style="margin-bottom: 12px; display: flex; align-items: center; gap: 16px; flex-wrap: wrap;">
          <span style="font-size: 13px; color: #67c23a; font-weight: 600;">实际支出合计：¥{{ fmtMoney(allExpenseTotal) }}</span>
          <span style="font-size: 13px; color: #67c23a; font-weight: 600;">0报账合计：¥{{ fmtMoney(allZeroTotal) }}</span>
        </div>
        <div class="table-wrapper">
        <el-table :data="allList" stripe border size="small" v-loading="loading">
          <el-table-column prop="applicant" label="申请人" width="90" />
          <el-table-column prop="expenseType" label="类别" width="90" />
          <el-table-column prop="amount" label="金额" width="110">
            <template #default="{ row }">¥{{ fmtMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column prop="expenseStatus" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.expenseStatus)" size="small">
                {{ getStatusText(row.expenseStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="expenseDescription" label="说明" min-width="150" show-overflow-tooltip />
          <el-table-column label="附件" width="180" align="center">
            <template #default="{ row }">
              <div class="attachment-grid">
                <div class="grid-row">
                  <div class="grid-item" :class="row.invoiceUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl, 'invoice')">
                    <span>票1</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl2, 'invoice')">
                    <span>票2</span>
                  </div>
                  <div class="grid-item" :class="row.invoiceUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl3, 'invoice')">
                    <span>票3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.receiptUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl, 'receipt')">
                    <span>据1</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl2, 'receipt')">
                    <span>据2</span>
                  </div>
                  <div class="grid-item" :class="row.receiptUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl3, 'receipt')">
                    <span>据3</span>
                  </div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.paymentUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl, 'payment')">
                    <span>截1</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl2, 'payment')">
                    <span>截2</span>
                  </div>
                  <div class="grid-item" :class="row.paymentUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl3, 'payment')">
                    <span>截3</span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="expenseDate" label="日期" width="110" />
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="viewDetail(row)">查看</el-button>
              <el-button link type="danger" size="small" @click="del(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>

      <!-- 线下报账（需权限） -->
      <el-tab-pane label="线下报账" name="offline" v-if="userStore.canView('offline-expense')">
        <div style="margin-bottom: 12px; display: flex; align-items: center; gap: 16px; flex-wrap: wrap;">
          <el-button type="primary" size="small" @click="openOfflineDialog" v-if="userStore.canAdd('offline-expense')">新增线下报账</el-button>
          <span style="font-size: 13px; color: #67c23a; font-weight: 600;">支出合计：¥{{ fmtMoney(offlineExpenseTotal) }}</span>
          <span style="font-size: 13px; color: #f56c6c; font-weight: 600;">收入合计：¥{{ fmtMoney(offlineIncomeTotal) }}</span>
        </div>
        <div class="table-wrapper">
        <el-table :data="offlineList" stripe border size="small" v-loading="offlineLoading">
          <el-table-column prop="userName" label="报账人" width="90" />
          <el-table-column prop="projectName" label="项目名称" width="150" show-overflow-tooltip />
          <el-table-column prop="mainCategory" label="大类" width="100" />
          <el-table-column prop="subCategory" label="小类" width="100" />
          <el-table-column prop="amount" label="金额" width="110">
            <template #default="{ row }">¥{{ fmtMoney(row.amount) }}</template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column label="附件" width="180" align="center">
            <template #default="{ row }">
              <div class="attachment-grid">
                <div class="grid-row">
                  <div class="grid-item" :class="(row.processImage1 || row.invoiceUrl) ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.processImage1 || row.invoiceUrl, 'invoice')"><span>票1</span></div>
                  <div class="grid-item" :class="(row.processImage2 || row.invoiceUrl2) ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.processImage2 || row.invoiceUrl2, 'invoice')"><span>票2</span></div>
                  <div class="grid-item" :class="row.invoiceUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.invoiceUrl3, 'invoice')"><span>票3</span></div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="row.receiptUrl ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl, 'receipt')"><span>据1</span></div>
                  <div class="grid-item" :class="row.receiptUrl2 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl2, 'receipt')"><span>据2</span></div>
                  <div class="grid-item" :class="row.receiptUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.receiptUrl3, 'receipt')"><span>据3</span></div>
                </div>
                <div class="grid-row">
                  <div class="grid-item" :class="(row.paymentImage1 || row.paymentUrl) ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentImage1 || row.paymentUrl, 'payment')"><span>截1</span></div>
                  <div class="grid-item" :class="(row.paymentImage2 || row.paymentUrl2) ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentImage2 || row.paymentUrl2, 'payment')"><span>截2</span></div>
                  <div class="grid-item" :class="row.paymentUrl3 ? 'has-data' : 'no-data'" @click="handleAttachmentClick(row.paymentUrl3, 'payment')"><span>截3</span></div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" size="small" @click="delOffline(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 线下报账弹窗 -->
    <el-dialog v-model="offlineDialogVisible" title="新增线下报账" width="600px">
      <el-form :model="offlineForm" label-width="80px">
        <el-form-item label="项目名称">
          <el-input v-model="offlineForm.projectName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="大类" required>
          <el-select v-model="offlineForm.mainCategory" placeholder="请选择大类" style="width: 100%">
            <el-option label="运营支出" value="运营支出" />
            <el-option label="运营收入" value="运营收入" />
            <el-option label="项目收入" value="项目收入" />
            <el-option label="项目支出" value="项目支出" />
          </el-select>
        </el-form-item>
        <el-form-item label="小类">
          <el-select v-model="offlineForm.subCategory" placeholder="请选择小类" style="width: 100%">
            <el-option label="房租物业" value="房租物业" />
            <el-option label="水电" value="水电" />
            <el-option label="通信" value="通信" />
            <el-option label="办公用品" value="办公用品" />
            <el-option label="招待" value="招待" />
            <el-option label="激励" value="激励" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="offlineForm.amount" :precision="2" :min="0" style="width: 100%" />
          <div style="font-size:12px;color:#999;margin-top:4px;">
            支出类（运营支出/项目支出）保存时将自动转为负数
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="offlineForm.remark" type="textarea" rows="3" placeholder="备注信息" />
        </el-form-item>
        <el-form-item label="发票">
          <div style="display:flex;gap:12px;flex-wrap:wrap;">
            <template v-for="key in ['invoiceUrl', 'invoiceUrl2', 'invoiceUrl3']" :key="key">
              <div v-if="offlineForm[key]" style="display:flex;align-items:center;gap:4px;border:1px solid #e4e7ed;border-radius:4px;padding:4px 8px;">
                <el-image v-if="!offlineForm[key].endsWith('.pdf')" style="width:40px;height:40px;" :src="offlineForm[key]" fit="cover" :preview-src-list="[offlineForm[key]]" />
                <a v-else :href="offlineForm[key]" target="_blank" style="font-size:12px;color:#409eff;">发票PDF</a>
                <el-button link type="danger" size="small" @click="offlineForm[key] = ''"><el-icon><Delete /></el-icon></el-button>
              </div>
              <el-upload v-else action="#" :auto-upload="false" :on-change="(f) => handleOfflineFileChange(f, key)" :show-file-list="false" accept=".pdf,.jpg,.jpeg,.png">
                <el-button size="small" type="primary"><el-icon><Upload /></el-icon>发票{{ key.endsWith('2') ? '2' : key.endsWith('3') ? '3' : '1' }}</el-button>
              </el-upload>
            </template>
          </div>
        </el-form-item>
        <el-form-item label="收据">
          <div style="display:flex;gap:12px;flex-wrap:wrap;">
            <template v-for="key in ['receiptUrl', 'receiptUrl2', 'receiptUrl3']" :key="key">
              <div v-if="offlineForm[key]" style="display:flex;align-items:center;gap:4px;border:1px solid #e4e7ed;border-radius:4px;padding:4px 8px;">
                <el-image style="width:40px;height:40px;" :src="offlineForm[key]" fit="cover" :preview-src-list="[offlineForm[key]]" />
                <el-button link type="danger" size="small" @click="offlineForm[key] = ''"><el-icon><Delete /></el-icon></el-button>
              </div>
              <el-upload v-else action="#" :auto-upload="false" :on-change="(f) => handleOfflineFileChange(f, key)" :show-file-list="false" accept=".jpg,.jpeg,.png">
                <el-button size="small" type="primary"><el-icon><Upload /></el-icon>收据{{ key.endsWith('2') ? '2' : key.endsWith('3') ? '3' : '1' }}</el-button>
              </el-upload>
            </template>
          </div>
        </el-form-item>
        <el-form-item label="支付截图">
          <div style="display:flex;gap:12px;flex-wrap:wrap;">
            <template v-for="key in ['paymentUrl', 'paymentUrl2', 'paymentUrl3']" :key="key">
              <div v-if="offlineForm[key]" style="display:flex;align-items:center;gap:4px;border:1px solid #e4e7ed;border-radius:4px;padding:4px 8px;">
                <el-image style="width:40px;height:40px;" :src="offlineForm[key]" fit="cover" :preview-src-list="[offlineForm[key]]" />
                <el-button link type="danger" size="small" @click="offlineForm[key] = ''"><el-icon><Delete /></el-icon></el-button>
              </div>
              <el-upload v-else action="#" :auto-upload="false" :on-change="(f) => handleOfflineFileChange(f, key)" :show-file-list="false" accept=".jpg,.jpeg,.png">
                <el-button size="small" type="primary"><el-icon><Upload /></el-icon>截图{{ key.endsWith('2') ? '2' : key.endsWith('3') ? '3' : '1' }}</el-button>
              </el-upload>
            </template>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="offlineDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOffline">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑报账' : '新增报账'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="类别" prop="expenseType">
          <el-select v-model="form.expenseType" placeholder="选择类别" style="width: 100%">
            <el-option label="餐饮" value="餐饮" />
            <el-option label="其他代购" value="其他代购" />
            <el-option label="打车" value="打车" />
            <el-option label="油费" value="油费" />
            <el-option label="高速费" value="高速费" />
            <el-option label="办公用品" value="办公用品" />
            <el-option label="住宿" value="住宿" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number v-model="form.amount" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="日期" prop="expenseDate">
          <el-date-picker v-model="form.expenseDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="说明" prop="expenseDescription">
          <el-input v-model="form.expenseDescription" type="textarea" rows="3" placeholder="费用说明" />
        </el-form-item>
        <el-form-item label="附件">
          <div class="upload-section">
            <!-- 发票 -->
            <div class="upload-row">
              <span class="upload-label">发票</span>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <template v-for="i in 3" :key="'inv'+i">
                  <el-upload v-if="!form['invoiceFile'+i]" action="#" :auto-upload="false" :on-change="(f) => handleFileChange(f, 'invoiceFile'+i)" :show-file-list="false" accept=".pdf,.jpg,.jpeg,.png">
                    <el-button size="small" type="primary"><el-icon><Upload /></el-icon>上传</el-button>
                  </el-upload>
                  <template v-else>
                    <el-link type="primary" size="small" @click="previewFile(form['invoiceFile'+i])">{{ getFileName(form['invoiceFile'+i]) }}</el-link>
                    <el-button link type="danger" size="small" @click="removeFile('invoiceFile'+i)"><el-icon><Delete /></el-icon></el-button>
                  </template>
                </template>
              </div>
            </div>
            <!-- 收据 -->
            <div class="upload-row">
              <span class="upload-label">收据</span>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <template v-for="i in 3" :key="'rcp'+i">
                  <el-upload v-if="!form['receiptFile'+i]" action="#" :auto-upload="false" :on-change="(f) => handleFileChange(f, 'receiptFile'+i)" :show-file-list="false" accept=".pdf,.jpg,.jpeg,.png">
                    <el-button size="small" type="primary"><el-icon><Upload /></el-icon>上传</el-button>
                  </el-upload>
                  <template v-else>
                    <el-link type="primary" size="small" @click="previewFile(form['receiptFile'+i])">{{ getFileName(form['receiptFile'+i]) }}</el-link>
                    <el-button link type="danger" size="small" @click="removeFile('receiptFile'+i)"><el-icon><Delete /></el-icon></el-button>
                  </template>
                </template>
              </div>
            </div>
            <!-- 支付截图 -->
            <div class="upload-row">
              <span class="upload-label">支付截图</span>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <template v-for="i in 3" :key="'pay'+i">
                  <el-upload v-if="!form['paymentFile'+i]" action="#" :auto-upload="false" :on-change="(f) => handleFileChange(f, 'paymentFile'+i)" :show-file-list="false" accept=".pdf,.jpg,.jpeg,.png">
                    <el-button size="small" type="primary"><el-icon><Upload /></el-icon>上传</el-button>
                  </el-upload>
                  <template v-else>
                    <el-link type="primary" size="small" @click="previewFile(form['paymentFile'+i])">{{ getFileName(form['paymentFile'+i]) }}</el-link>
                    <el-button link type="danger" size="small" @click="removeFile('paymentFile'+i)"><el-icon><Delete /></el-icon></el-button>
                  </template>
                </template>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElImage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { Upload, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

const userStore = useUserStore()
const activeTab = ref('mine')
const loading = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)

const isAdmin = computed(() => {
  return userStore.user?.roleName === '管理员' || userStore.user?.roleId === 1
})

const myList = ref([])
const pendingList = ref([])
const allList = ref([])
const allExpenseTotal = computed(() => allList.value.filter(i => i.expenseStatus === 'APPROVED' && !(i.expenseDescription || '').includes('0')).reduce((s, i) => s + Math.abs(parseFloat(i.amount) || 0), 0))
const allZeroTotal = computed(() => allList.value.filter(i => i.expenseStatus === 'APPROVED' && (i.expenseDescription || '').includes('0')).reduce((s, i) => s + Math.abs(parseFloat(i.amount) || 0), 0))

const form = reactive({
  expenseType: '',
  amount: 0,
  expenseDescription: '',
  expenseDate: '',
  invoiceFile1: '', invoiceFile2: '', invoiceFile3: '',
  receiptFile1: '', receiptFile2: '', receiptFile3: '',
  paymentFile1: '', paymentFile2: '', paymentFile3: ''
})

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审批',
    'APPROVED': '已通过',
    'REJECTED': '已驳回'
  }
  return map[status] || status
}

const canEdit = (status) => {
  return status === 'PENDING'
}

const canDelete = (status) => {
  return status === 'PENDING' || status === 'REJECTED'
}

const fmtMoney = (v) => {
  if (!v) return '0.00'
  return Number(v).toFixed(2)
}

const loadMyList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/expense/list',
      method: 'get',
      params: { userId: userStore.user?.id }
    })
    if (res.code === 200) {
      myList.value = res.data || []
    }
  } catch (e) {
    console.error('加载我的报账失败', e)
  } finally {
    loading.value = false
  }
}

const loadPendingList = async () => {
  if (!isAdmin.value) return
  loading.value = true
  try {
    const res = await request({
      url: '/expense/pending',
      method: 'get'
    })
    if (res.code === 200) {
      pendingList.value = res.data || []
    }
  } catch (e) {
    console.error('加载待审批失败', e)
  } finally {
    loading.value = false
  }
}

const loadAllList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/expense/list',
      method: 'get'
    })
    if (res.code === 200) {
      allList.value = res.data || []
    }
  } catch (e) {
    console.error('加载全部报账失败', e)
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  editId.value = null
  form.expenseType = ''
  form.amount = 0
  form.expenseDescription = ''
  form.expenseDate = ''
  form.invoiceFile1 = ''; form.invoiceFile2 = ''; form.invoiceFile3 = ''
  form.receiptFile1 = ''; form.receiptFile2 = ''; form.receiptFile3 = ''
  form.paymentFile1 = ''; form.paymentFile2 = ''; form.paymentFile3 = ''
  dialogVisible.value = true
}

const openEdit = (row) => {
  editId.value = row.id
  form.expenseType = row.expenseType || ''
  form.amount = row.amount
  form.expenseDescription = row.expenseDescription || ''
  form.expenseDate = row.expenseDate || ''
  form.invoiceFile1 = row.invoiceUrl || ''; form.invoiceFile2 = row.invoiceUrl2 || ''; form.invoiceFile3 = row.invoiceUrl3 || ''
  form.receiptFile1 = row.receiptUrl || ''; form.receiptFile2 = row.receiptUrl2 || ''; form.receiptFile3 = row.receiptUrl3 || ''
  form.paymentFile1 = row.paymentUrl || ''; form.paymentFile2 = row.paymentUrl2 || ''; form.paymentFile3 = row.paymentUrl3 || ''
  dialogVisible.value = true
}

const getFileName = (url) => {
  if (!url) return ''
  const parts = url.split('/')
  return parts[parts.length - 1] || url
}

const handleFileChange = async (file, type) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({
      url: '/upload',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.code === 200 && res.data) {
      form[type] = res.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error('上传失败')
    }
  } catch (e) {
    console.error('上传失败', e)
    ElMessage.error('上传失败')
  }
}

const removeFile = (key) => {
  form[key] = ''
  ElMessage.success('删除成功')
}

const previewFile = (url) => {
  if (url) {
    window.open(url, '_blank')
  }
}

const handleAttachmentClick = (url, type) => {
  if (!url) return
  if (type === 'invoice') {
    // 发票直接下载
    const link = document.createElement('a')
    link.href = url
    link.download = getFileName(url)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  } else {
    // 收据和截图显示图片
    window.open(url, '_blank')
  }
}

const submit = async () => {
  if (!form.expenseType || !form.amount || !form.expenseDescription || !form.expenseDate) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    const data = {
      userId: userStore.user?.id,
      applicant: userStore.user?.realName || userStore.user?.username,
      expenseType: form.expenseType,
      amount: form.amount,
      expenseDescription: form.expenseDescription,
      expenseDate: form.expenseDate,
      invoiceUrl: form.invoiceFile1 || '',
      invoiceUrl2: form.invoiceFile2 || '',
      invoiceUrl3: form.invoiceFile3 || '',
      receiptUrl: form.receiptFile1 || '',
      receiptUrl2: form.receiptFile2 || '',
      receiptUrl3: form.receiptFile3 || '',
      paymentUrl: form.paymentFile1 || '',
      paymentUrl2: form.paymentFile2 || '',
      paymentUrl3: form.paymentFile3 || ''
    }
    if (data.expenseDate) {
      const d = new Date(data.expenseDate)
      data.expenseDate = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
    if (editId.value) {
      await request({ url: `/expense/update/${editId.value}`, method: 'put', data })
      ElMessage.success('修改成功')
    } else {
      await request({ url: '/expense/save', method: 'post', data })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadMyList()
    loadAllList()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const del = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该报账吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({ url: `/expense/delete/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadMyList()
    loadPendingList()
    loadAllList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const approve = async (row, action) => {
  try {
    await ElMessageBox.confirm(
      `确定要${action === 'APPROVED' ? '同意' : '驳回'}该报账吗？`,
      '确认审批',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await request({ url: `/expense/approve/${row.id}`, method: 'post', params: { action } })
    ElMessage.success('审批成功')
    loadPendingList()
    loadAllList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('审批失败')
    }
  }
}

const withdraw = async (row) => {
  openEdit(row)
}

// 线下报账
const offlineList = ref([])
const offlineLoading = ref(false)
const offlineExpenseTotal = computed(() => offlineList.value.filter(i => i.amount < 0).reduce((s, i) => s + (parseFloat(i.amount) || 0), 0))
const offlineIncomeTotal = computed(() => offlineList.value.filter(i => i.amount >= 0).reduce((s, i) => s + (parseFloat(i.amount) || 0), 0))
const offlineDialogVisible = ref(false)
const offlineForm = reactive({
  projectName: '', mainCategory: '', subCategory: '', amount: 0, remark: '',
  invoiceUrl: '', invoiceUrl2: '', invoiceUrl3: '',
  receiptUrl: '', receiptUrl2: '', receiptUrl3: '',
  paymentUrl: '', paymentUrl2: '', paymentUrl3: ''
})

const loadOfflineList = async () => {
  offlineLoading.value = true
  try {
    const res = await request({ url: '/offline-expense/list', method: 'get' })
    if (res.code === 200) offlineList.value = res.data || []
  } catch (e) { console.error(e) } finally { offlineLoading.value = false }
}

const openOfflineDialog = () => {
  Object.assign(offlineForm, { projectName: '', mainCategory: '', subCategory: '', amount: 0, remark: '', invoiceUrl: '', invoiceUrl2: '', invoiceUrl3: '', receiptUrl: '', receiptUrl2: '', receiptUrl3: '', paymentUrl: '', paymentUrl2: '', paymentUrl3: '' })
  offlineDialogVisible.value = true
}

const handleOfflineFileChange = async (file, field) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({ url: '/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) {
      offlineForm[field] = res.data.url
      ElMessage.success('上传成功')
    } else { ElMessage.error('上传失败') }
  } catch (e) { ElMessage.error('上传失败') }
}

const submitOffline = async () => {
  if (!offlineForm.mainCategory || !offlineForm.amount) { ElMessage.warning('请填写大类和金额'); return }
  try {
    const isExpense = offlineForm.mainCategory.includes('支出')
    const data = {
      ...offlineForm,
      amount: isExpense ? -Math.abs(offlineForm.amount) : Math.abs(offlineForm.amount),
      userId: userStore.user?.id,
      userName: userStore.user?.realName || userStore.user?.username
    }
    const res = await request({ url: '/offline-expense/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); offlineDialogVisible.value = false; loadOfflineList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

const delOffline = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该线下报账吗？', '确认删除', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await request({ url: `/offline-expense/delete/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadOfflineList()
  } catch (e) { if (e !== 'cancel') ElMessage.error('删除失败') }
}

const viewDetail = (row) => {
  const attachmentHtml = `
    <div class="detail-attachment-grid">
      <div class="detail-grid-row">
        <div class="detail-grid-item ${(row.processImage1 || row.invoiceUrl) ? 'has-data' : 'no-data'}" onclick="window.open('${row.processImage1 || row.invoiceUrl || ''}', '_blank')">票1</div>
        <div class="detail-grid-item ${(row.processImage2 || row.invoiceUrl2) ? 'has-data' : 'no-data'}" onclick="window.open('${row.processImage2 || row.invoiceUrl2 || ''}', '_blank')">票2</div>
        <div class="detail-grid-item ${row.invoiceUrl3 ? 'has-data' : 'no-data'}" onclick="window.open('${row.invoiceUrl3 || ''}', '_blank')">票3</div>
      </div>
      <div class="detail-grid-row">
        <div class="detail-grid-item ${row.receiptUrl ? 'has-data' : 'no-data'}" onclick="window.open('${row.receiptUrl || ''}', '_blank')">据1</div>
        <div class="detail-grid-item ${row.receiptUrl2 ? 'has-data' : 'no-data'}" onclick="window.open('${row.receiptUrl2 || ''}', '_blank')">据2</div>
        <div class="detail-grid-item ${row.receiptUrl3 ? 'has-data' : 'no-data'}" onclick="window.open('${row.receiptUrl3 || ''}', '_blank')">据3</div>
      </div>
      <div class="detail-grid-row">
        <div class="detail-grid-item ${(row.paymentImage1 || row.paymentUrl) ? 'has-data' : 'no-data'}" onclick="window.open('${row.paymentImage1 || row.paymentUrl || ''}', '_blank')">截1</div>
        <div class="detail-grid-item ${(row.paymentImage2 || row.paymentUrl2) ? 'has-data' : 'no-data'}" onclick="window.open('${row.paymentImage2 || row.paymentUrl2 || ''}', '_blank')">截2</div>
        <div class="detail-grid-item ${row.paymentUrl3 ? 'has-data' : 'no-data'}" onclick="window.open('${row.paymentUrl3 || ''}', '_blank')">截3</div>
      </div>
    </div>
  `
  
  ElMessageBox.alert(
    `<div style="line-height: 1.8">
      <p><strong>申请人：</strong>${row.applicant || '未知'}</p>
      <p><strong>类别：</strong>${row.expenseType || '-'}</p>
      <p><strong>金额：</strong>¥${fmtMoney(row.amount)}</p>
      <p><strong>日期：</strong>${row.expenseDate || '-'}</p>
      <p><strong>状态：</strong>${getStatusText(row.expenseStatus)}</p>
      <p><strong>说明：</strong>${row.expenseDescription || '-'}</p>
      <p><strong>附件：</strong></p>
      ${attachmentHtml}
    </div>`,
    '报账详情',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭',
      customClass: 'expense-detail-dialog'
    }
  )
}

onMounted(() => {
  loadMyList()
  loadPendingList()
  loadAllList()
  loadOfflineList()
})
</script>

<style scoped>
.expense-container {
  padding: 20px;
}

.upload-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.upload-label {
  width: 80px;
  color: #606266;
  font-size: 14px;
}

.upload-inline {
  display: inline-block;
}

.file-name {
  color: #409eff;
  cursor: pointer;
  font-size: 13px;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-name:hover {
  text-decoration: underline;
}

.attachment-grid {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.grid-row {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.grid-item {
  width: 36px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-size: 11px;
  cursor: pointer;
  transition: all 0.2s;
}

.grid-item.has-data {
  background: #67c23a;
  color: #fff;
}

.grid-item.has-data:hover {
  background: #85ce61;
}

.grid-item.no-data {
  background: #dcdfe6;
  color: #909399;
  cursor: not-allowed;
}

.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
</style>
