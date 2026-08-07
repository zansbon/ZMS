<template>
  <div class="workbench-container">
    <!-- 两个模块并排 -->
    <div class="module-grid">
      <!-- 待办事务模块 -->
      <div class="module-section task-section">
        <div class="module-header task-header">
          <span class="module-title">待办事务</span>
          <div class="header-actions">
            <el-button size="small" type="success" @click="openDialog(null)" v-if="userStore.canAdd('workbench')" style="margin-right: 8px;">新增交办事务</el-button>
            <el-button type="primary" link @click="goHistory">历史事务</el-button>
          </div>
        </div>
        <div class="module-body" v-loading="taskLoading">
          <div v-if="!pendingListShow.length && !taskLoading" class="empty-tip">
            <el-empty description="暂无待办事务" :image-size="60" />
          </div>
          <div class="item-card" v-for="(item, index) in pendingListShow" :key="item.id">
            <div class="item-row">
              <span class="item-index">{{ index + 1 }}</span>
              <span class="item-title clickable" @click="viewTaskDetail(item)">{{ item.title }}</span>
              <span class="item-content-text">{{ item.content || '' }}</span>
            </div>
          </div>
          <div class="more-link">
            <el-button type="primary" link @click="goPending">更多...</el-button>
          </div>
        </div>
      </div>

      <!-- 记事本模块 -->
      <div class="module-section note-section">
        <div class="module-header note-header">
          <span class="module-title">记事本</span>
          <div class="header-actions">
            <el-button type="primary" link @click="openNoteDialog(null)">新增</el-button>
          </div>
        </div>
        <div class="module-body" v-loading="noteLoading">
          <div v-if="!noteListShow.length && !noteLoading" class="empty-tip">
            <el-empty description="暂无记事" :image-size="60" />
          </div>
          <div class="item-card" v-for="(item, index) in noteListShow" :key="item.id">
            <div class="item-row">
              <span class="item-index">{{ index + 1 }}</span>
              <span class="item-title clickable" @click="viewNote(item)">{{ item.title }}</span>
              <span class="item-content-text">{{ item.content || '' }}</span>
              <span class="item-date">{{ formatDate(item.createDate) }}</span>
            </div>
          </div>
          <div class="more-link">
            <el-button type="primary" link @click="goNoteList">更多...</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 建设清单 / 物料成本 / 报价 Tabs -->
    <div class="catalog-section">
      <el-tabs v-model="catalogTab" type="border-card" @tab-change="onCatalogTabChange">
        <el-tab-pane label="建设清单" name="catalog">
          <template #header>
            <span>建设清单</span>
          </template>
          <div class="tab-action-bar">
            <el-input v-model="catalogSearch.keyword" placeholder="搜索名称" clearable style="width: 100%; max-width: 200px;" @clear="loadCatalogList" @keyup.enter="loadCatalogList" />
            <el-button type="primary" @click="loadCatalogList">搜索</el-button>
            <el-button type="success" @click="openCatalogDialog(null)">新增建设清单</el-button>
          </div>
          <el-table :data="catalogList" stripe border v-loading="catalogLoading" style="width: 100%;">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="catalogName" label="清单名称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="catalogCode" label="编号" width="200" show-overflow-tooltip />
            <el-table-column label="查看" width="80" align="center">
              <template #default="{ row }">
                <el-button v-if="row.quoteUrl || row.costUrl" type="primary" link size="small" @click="viewCatalogFiles(row)">查看</el-button>
                <span v-else style="color:#ccc;font-size:12px;">无</span>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openCatalogDialog(row)">编辑</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDeleteCatalog(row.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="物料成本" name="material">
          <template #header>
            <span>物料成本</span>
          </template>
          <div class="tab-action-bar">
            <el-input v-model="materialSearch.keyword" placeholder="搜索名称/型号" clearable style="width: 200px;" @clear="loadMaterialList" @keyup.enter="loadMaterialList" />
            <el-button type="primary" @click="loadMaterialList">搜索</el-button>
            <el-button type="success" @click="openMaterialDialog(null)">新增物料成本</el-button>
          </div>
          <el-table :data="materialList" stripe border v-loading="materialLoading" style="width: 100%;">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="category" label="分类" width="100" />
            <el-table-column prop="name" label="名称" min-width="120" show-overflow-tooltip />
            <el-table-column prop="model" label="型号" width="150" show-overflow-tooltip />
            <el-table-column prop="specification" label="规格" width="100" show-overflow-tooltip />
            <el-table-column prop="manufacturer" label="厂家" width="120" show-overflow-tooltip />
            <el-table-column prop="contact" label="联系方式" width="120" />
            <el-table-column prop="cost" label="成本价" width="100" align="right">
              <template #default="{ row }">{{ row.cost ? '¥' + Number(row.cost).toFixed(2) : '-' }}</template>
            </el-table-column>
            <el-table-column prop="marketPrice" label="市场价" width="100" align="right">
              <template #default="{ row }">{{ row.marketPrice ? '¥' + Number(row.marketPrice).toFixed(2) : '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openMaterialDialog(row)">编辑</el-button>
                <el-popconfirm title="确定删除该记录？" @confirm="handleDeleteMaterial(row.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="报价" name="quote">
          <template #header>
            <span>报价</span>
          </template>
          <div class="tab-action-bar">
            <el-input v-model="quoteSearch.keyword" placeholder="搜索项目名称/编号" clearable style="width: 200px;" @clear="loadQuoteList" @keyup.enter="loadQuoteList" />
            <el-button type="primary" @click="loadQuoteList">搜索</el-button>
            <el-button type="success" @click="openQuoteDialog(null)">新增报价</el-button>
          </div>
          <div class="table-wrapper">
          <el-table :data="quoteList" stripe border v-loading="quoteLoading" style="width: 100%;">
            <el-table-column prop="projectNo" label="编号" min-width="100" show-overflow-tooltip />
            <el-table-column prop="projectName" label="项目名称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="customerName" label="客户" min-width="120" show-overflow-tooltip />
            <el-table-column prop="quoteUnit" label="报价单位" min-width="140" show-overflow-tooltip />
            <el-table-column prop="quoteAmount" label="金额" min-width="120" align="right">
              <template #default="{ row }">{{ row.quoteAmount ? '¥' + Number(row.quoteAmount).toFixed(2) : '-' }}</template>
            </el-table-column>
            <el-table-column prop="quoteDate" label="报价日期" min-width="110" show-overflow-tooltip />
            <el-table-column prop="remark" label="备注" min-width="100" show-overflow-tooltip />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openQuoteItemsDialog(row)">查看明细</el-button>
                <el-button type="warning" link size="small" @click="openQuoteDialog(row)">编辑</el-button>
                <el-popconfirm title="确定删除该报价？" @confirm="handleDeleteQuote(row.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 建设清单 - 查看附件弹窗 -->
    <el-dialog v-model="catalogViewVisible" :title="'附件 - ' + catalogViewData.catalogName" width="700px" destroy-on-close>
      <div v-if="!catalogViewData.quoteUrl && !catalogViewData.costUrl" style="text-align:center;color:#999;padding:40px;">暂无附件</div>
      <div v-else>
        <div v-if="catalogViewData.quoteUrl" style="margin-bottom:16px;">
          <div style="font-weight:500;margin-bottom:8px;">报价文件</div>
          <el-image :src="catalogViewData.quoteUrl" :preview-src-list="[catalogViewData.quoteUrl]" fit="contain" style="max-width:100%;max-height:500px;" />
        </div>
        <div v-if="catalogViewData.costUrl">
          <div style="font-weight:500;margin-bottom:8px;">成本文件</div>
          <el-image :src="catalogViewData.costUrl" :preview-src-list="[catalogViewData.costUrl]" fit="contain" style="max-width:100%;max-height:500px;" />
        </div>
      </div>
      <template #footer>
        <el-button @click="catalogViewVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 建设清单 - 新增/编辑弹窗 -->
    <el-dialog v-model="catalogDialogVisible" :title="catalogForm.id ? '编辑建设清单' : '新增建设清单'" width="500px" destroy-on-close>
      <el-form :model="catalogForm" :rules="catalogRules" ref="catalogFormRef" label-width="100px">
        <el-form-item label="清单名称" prop="catalogName">
          <el-input v-model="catalogForm.catalogName" />
        </el-form-item>
        <el-form-item label="编号" prop="catalogCode">
          <el-input v-model="catalogForm.catalogCode" />
        </el-form-item>
        <el-form-item label="报价文件">
          <el-upload action="#" :auto-upload="false" :on-change="(file) => handleCatalogUpload(file, 'quoteUrl')" :show-file-list="false">
            <el-button size="small" type="primary">上传</el-button>
          </el-upload>
          <el-link v-if="catalogForm.quoteUrl" type="primary" size="small" style="margin-left: 8px" @click="window.open(catalogForm.quoteUrl, '_blank')">查看</el-link>
        </el-form-item>
        <el-form-item label="成本文件">
          <el-upload action="#" :auto-upload="false" :on-change="(file) => handleCatalogUpload(file, 'costUrl')" :show-file-list="false">
            <el-button size="small" type="primary">上传</el-button>
          </el-upload>
          <el-link v-if="catalogForm.costUrl" type="primary" size="small" style="margin-left: 8px" @click="window.open(catalogForm.costUrl, '_blank')">查看</el-link>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="catalogForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catalogDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="catalogSaving" @click="handleSaveCatalog">确定</el-button>
      </template>
    </el-dialog>

    <!-- 物料成本 - 新增/编辑弹窗 -->
    <el-dialog v-model="materialDialogVisible" :title="materialForm.id ? '编辑物料成本' : '新增物料成本'" width="550px" destroy-on-close>
      <el-form :model="materialForm" label-width="80px">
        <el-form-item label="分类"><el-input v-model="materialForm.category" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="materialForm.name" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="materialForm.model" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="materialForm.specification" /></el-form-item>
        <el-form-item label="参数"><el-input v-model="materialForm.parameters" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="厂家"><el-input v-model="materialForm.manufacturer" /></el-form-item>
        <el-form-item label="联系方式"><el-input v-model="materialForm.contact" /></el-form-item>
        <el-form-item label="成本价"><el-input-number v-model="materialForm.cost" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="市场价"><el-input-number v-model="materialForm.marketPrice" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="materialDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="materialSaving" @click="handleSaveMaterial">确定</el-button>
      </template>
    </el-dialog>

    <!-- 报价 - 新增/编辑弹窗 -->
    <el-dialog v-model="quoteDialogVisible" :title="quoteForm.id ? '编辑报价' : '新增报价'" width="550px" destroy-on-close>
      <el-form :model="quoteForm" :rules="quoteRules" ref="quoteFormRef" label-width="100px">
        <el-form-item label="编号">
          <el-input v-model="quoteForm.projectNo" />
        </el-form-item>
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="quoteForm.projectName" />
        </el-form-item>
        <el-form-item label="客户">
          <el-input v-model="quoteForm.customerName" />
        </el-form-item>
        <el-form-item label="报价单位">
          <el-input v-model="quoteForm.quoteUnit" />
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="quoteForm.quoteAmount" :precision="2" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="报价日期">
          <el-date-picker v-model="quoteForm.quoteDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="quoteForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quoteDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="quoteSaving" @click="handleSaveQuote">确定</el-button>
      </template>
    </el-dialog>

    <!-- 报价明细弹窗 -->
    <el-dialog v-model="quoteItemsVisible" :title="'报价明细 - ' + quoteCurrentProject.projectName" width="900px" destroy-on-close>
      <div style="margin-bottom: 12px">
        <el-button type="success" size="small" @click="openQuoteItemForm(null)">新增明细项</el-button>
      </div>
      <el-table :data="quoteItemList" stripe border size="small">
        <el-table-column prop="itemNo" label="序号" width="60" align="center" />
        <el-table-column prop="itemType" label="类型" width="80" />
        <el-table-column prop="model" label="型号" width="100" show-overflow-tooltip />
        <el-table-column prop="specification" label="规格" width="100" show-overflow-tooltip />
        <el-table-column prop="parameters" label="参数" width="120" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="60" align="center" />
        <el-table-column prop="quantity" label="数量" width="70" align="center" />
        <el-table-column prop="unitPrice" label="单价" width="100" align="right">
          <template #default="{ row }">{{ row.unitPrice ? '¥' + Number(row.unitPrice).toFixed(2) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计" width="100" align="right">
          <template #default="{ row }">{{ row.subtotal ? '¥' + Number(row.subtotal).toFixed(2) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="80" show-overflow-tooltip />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openQuoteItemForm(row)">编辑</el-button>
            <el-popconfirm title="确定删除该明细项？" @confirm="handleDeleteQuoteItem(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="quoteItemsVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 报价明细项 - 新增/编辑弹窗 -->
    <el-dialog v-model="quoteItemFormVisible" :title="quoteItemForm.id ? '编辑明细项' : '新增明细项'" width="550px" destroy-on-close append-to-body>
      <el-form :model="quoteItemForm" label-width="80px">
        <el-form-item label="序号"><el-input-number v-model="quoteItemForm.itemNo" :min="1" style="width: 100%;" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="quoteItemForm.itemType" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="quoteItemForm.model" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="quoteItemForm.specification" /></el-form-item>
        <el-form-item label="参数"><el-input v-model="quoteItemForm.parameters" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="quoteItemForm.unit" /></el-form-item>
        <el-form-item label="数量"><el-input-number v-model="quoteItemForm.quantity" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="单价"><el-input-number v-model="quoteItemForm.unitPrice" :precision="2" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="quoteItemForm.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quoteItemFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="quoteSaving" @click="handleSaveQuoteItem">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑交办事务弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑交办事务' : '新增交办事务'" :width="isMobile ? '95%' : '600px'">
      <el-form :model="form" label-width="100px">
        <el-form-item label="事务标题" required>
          <el-input v-model="form.title" placeholder="请输入事务标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入事务内容" />
        </el-form-item>
        <el-form-item label="时限(截止日期)">
          <el-date-picker v-model="form.deadline" type="date" placeholder="选择截止日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="交办给">
          <el-select v-model="form.assignToUserId" placeholder="选择员工" style="width: 100%" filterable @change="handleUserSelect">
            <el-option v-for="user in userList" :key="user.id" :label="user.realName || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="附件">
          <div class="upload-area">
            <el-button size="small" type="primary" plain @click="pickTaskFile">上传附件</el-button>
            <span style="font-size:12px;color:#909399;margin-left:8px;">支持Word、Excel、PPT</span>
          </div>
          <div class="attachment-list" v-if="form.attachments.length">
            <div class="attachment-item" v-for="(file, index) in form.attachments" :key="index">
              <el-icon><Document /></el-icon>
              <span class="attachment-name">{{ file.name }}</span>
              <el-button link type="danger" size="small" @click="removeTaskAttachment(index)">删除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑进展弹窗 -->
    <el-dialog v-model="progressDialogVisible" title="编辑进展" :width="isMobile ? '95%' : '500px'">
      <el-form label-width="80px">
        <el-form-item label="进展内容">
          <el-input v-model="progressForm.progress" type="textarea" :rows="4" placeholder="请输入进展情况" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingProgress" @click="handleSaveProgress">保存</el-button>
      </template>
    </el-dialog>

    <!-- 新增记事本弹窗 -->
    <el-dialog v-model="noteDialogVisible" title="新增记事" :width="isMobile ? '95%' : '600px'">
      <el-form :model="noteForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="noteForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="noteForm.content" type="textarea" :rows="6" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="附件">
          <div class="upload-area">
            <el-button size="small" type="primary" plain @click="pickNoteFile">上传附件</el-button>
            <span style="font-size:12px;color:#909399;margin-left:8px;">支持Word、Excel、PPT</span>
          </div>
          <div class="attachment-list" v-if="noteForm.attachments.length">
            <div class="attachment-item" v-for="(file, index) in noteForm.attachments" :key="index">
              <el-icon><Document /></el-icon>
              <span class="attachment-name">{{ file.name }}</span>
              <el-button link type="danger" size="small" @click="removeNoteAttachment(index)">删除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noteDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingNote" @click="handleSaveNote">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看记事本内容弹窗 -->
    <el-dialog v-model="noteViewVisible" width="800px" class="note-detail-dialog" :show-close="true">
      <template #header>
        <div class="note-header dialog-note-header">
          <span class="module-title">{{ viewNoteData.title }}</span>
        </div>
      </template>
      <div class="detail-card">
        <el-descriptions :column="1" border content-style="padding: 10px 16px;">
          <el-descriptions-item label="内容">
            <div style="white-space: pre-wrap; word-break: break-word; line-height: 1.6;">{{ viewNoteData.content || '暂无内容' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="附件" v-if="viewNoteData.attachments.length">
            <div class="attachment-list">
              <div class="attachment-item" v-for="(file, index) in viewNoteData.attachments" :key="index">
                <el-icon><Document /></el-icon>
                <el-link type="primary" @click="downloadFile(file.url, file.name)">{{ file.name }}</el-link>
              </div>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="入库日期">{{ viewNoteData.createDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ viewNoteData.userName || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="noteViewVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 待办事务详情弹窗 -->
    <el-dialog v-model="taskDetailVisible" width="800px" class="task-detail-dialog" :show-close="true">
      <template #header>
        <div class="task-header dialog-task-header">
          <span class="module-title">{{ taskDetailData.title }}</span>
        </div>
      </template>
      <div class="detail-card">
        <el-descriptions :column="1" border content-style="padding: 10px 16px;">
          <el-descriptions-item label="内容">
            <div style="white-space: pre-wrap; word-break: break-word; line-height: 1.6;">{{ taskDetailData.content || '暂无内容' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="时限">{{ taskDetailData.deadline || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="交办给">{{ taskDetailData.assignToUserName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="当前进展">
            <div style="white-space: pre-wrap; word-break: break-word; line-height: 1.6;">{{ taskDetailData.progress || '暂无进展' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="附件">
            <div v-if="taskDetailData.attachments.length">
              <div class="attachment-item" v-for="(file, index) in taskDetailData.attachments" :key="index" style="display:flex;align-items:center;gap:6px;margin-bottom:4px;">
                <el-icon><Document /></el-icon>
                <el-link type="primary" @click="downloadFile(file.url, file.name)">{{ file.name }}</el-link>
                <el-button link type="danger" size="small" @click="taskDetailData.attachments.splice(index, 1)" v-if="isAdmin">删除</el-button>
              </div>
            </div>
            <div v-else style="color:#909399;">暂无附件</div>
            <div style="margin-top:8px;" v-if="isAdmin">
              <el-button size="small" type="primary" plain @click="pickDetailTaskFile">上传附件</el-button>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="状态" v-if="isAdmin">
            <el-radio-group v-model="taskDetailData.completed">
              <el-radio :value="0">待办</el-radio>
              <el-radio :value="1">已办</el-radio>
            </el-radio-group>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <div class="reply-section">
        <span class="reply-label">回复进展</span>
        <el-input v-model="progressForm.progress" type="textarea" :rows="3" placeholder="请输入进展情况" />
      </div>
      <template #footer>
        <el-button @click="taskDetailVisible = false">关闭</el-button>
        <el-button type="primary" :loading="savingProgress" @click="handleSaveProgressFromDetail">保存进展</el-button>
        <el-button type="success" v-if="isAdmin" @click="handleSaveTaskDetail">保存编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import { getQuoteProjectList, saveQuoteProject, deleteQuoteProject, getQuoteItems, saveQuoteItem, deleteQuoteItem } from '@/api/quote'
import { getMaterialCostList, saveMaterialCost, deleteMaterialCost } from '@/api/material'

const router = useRouter()
const userStore = useUserStore()

const taskLoading = ref(false)
const saving = ref(false)
const savingProgress = ref(false)
const isMobile = ref(false)
const dialogVisible = ref(false)
const progressDialogVisible = ref(false)
const list = ref([])
const userList = ref([])

const form = reactive({
  id: null, title: '', content: '', deadline: '',
  assignToUserId: null, assignToUserName: '', completed: 0, attachments: []
})

const progressForm = reactive({ id: null, progress: '' })

const noteLoading = ref(false)
const savingNote = ref(false)
const noteDialogVisible = ref(false)
const noteViewVisible = ref(false)
const noteList = ref([])

const noteForm = reactive({ title: '', content: '', attachments: [] })
const viewNoteData = reactive({ title: '', content: '', createDate: '', userName: '', attachments: [] })
const taskDetailData = reactive({ id: null, title: '', content: '', deadline: '', assignToUserName: '', progress: '', attachments: [], completed: 0 })
const taskDetailVisible = ref(false)

const isAdmin = computed(() => userStore.user?.roleId === 1)
const pendingList = computed(() => list.value.filter(item => item.completed !== 1))
const pendingListShow = computed(() => pendingList.value.slice(0, 5))
const noteListShow = computed(() => noteList.value.slice(0, 5))

const checkMobile = () => { isMobile.value = window.innerWidth < 768 }
const formatDate = (date) => { if (!date) return ''; return (date + '').split(' ')[0] || date }
const canEditProgress = (item) => { return item.assignToUserId === userStore.user?.id }

const goHistory = () => { router.push({ path: '/workbench/history' }) }
const goPending = () => { router.push({ path: '/workbench/pending' }) }
const goNoteList = () => { router.push({ path: '/workbench/notebook' }) }

const loadUserList = async () => {
  try {
    const res = await request({ url: '/user/list', method: 'get' })
    if (res.code === 200) { userList.value = res.data || [] }
  } catch (e) { console.error('获取用户列表失败', e) }
}

const loadList = async () => {
  taskLoading.value = true
  try {
    const res = await request({ url: '/work-task/list', method: 'get', params: { userId: userStore.user?.id, roleId: userStore.user?.roleId } })
    if (res.code === 200) { list.value = res.data || [] }
  } catch (e) { console.error(e) } finally { taskLoading.value = false }
}

const loadNoteList = async () => {
  noteLoading.value = true
  try {
    const res = await request({ url: '/notebook/list', method: 'get', params: { userId: userStore.user?.id, isAdmin: isAdmin.value ? 1 : 0 } })
    if (res.code === 200) { noteList.value = res.data || [] }
  } catch (e) { console.error(e) } finally { noteLoading.value = false }
}

const openDialog = (row) => {
  if (row) {
    let attachments = []
    try { attachments = row.attachments ? JSON.parse(row.attachments) : [] } catch (e) { attachments = [] }
    Object.assign(form, { id: row.id, title: row.title, content: row.content || '', deadline: row.deadline ? row.deadline.split(' ')[0] : '', assignToUserId: row.assignToUserId, assignToUserName: row.assignToUserName || '', completed: 0, attachments })
  } else {
    Object.assign(form, { id: null, title: '', content: '', deadline: '', assignToUserId: null, assignToUserName: '', completed: 0, attachments: [] })
  }
  dialogVisible.value = true
}

const handleUserSelect = (userId) => {
  const user = userList.value.find(u => u.id === userId)
  if (user) { form.assignToUserName = user.realName || user.username }
}

const handleSave = async () => {
  if (!form.title) { ElMessage.warning('请输入事务标题'); return }
  saving.value = true
  try {
    const data = { id: form.id, title: form.title, content: form.content, deadline: form.deadline || null, assignToUserId: form.assignToUserId || null, assignToUserName: form.assignToUserName || null, completed: 0, createUserId: userStore.user?.id, createUserName: userStore.user?.realName || userStore.user?.username, attachments: JSON.stringify(form.attachments) }
    const res = await request({ url: '/work-task/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('保存失败') } finally { saving.value = false }
}

const openProgressDialog = (row) => {
  progressForm.id = row.id
  progressForm.progress = row.progress || ''
  progressDialogVisible.value = true
}

const viewTaskDetail = (item) => {
  let attachments = []
  try { attachments = item.attachments ? JSON.parse(item.attachments) : [] } catch (e) { attachments = [] }
  Object.assign(taskDetailData, {
    id: item.id,
    title: item.title,
    content: item.content || '',
    deadline: item.deadline ? item.deadline.split(' ')[0] : '',
    assignToUserName: item.assignToUserName || '',
    progress: item.progress || '',
    attachments,
    completed: item.completed === 1 ? 1 : 0
  })
  progressForm.id = item.id
  progressForm.progress = ''
  taskDetailVisible.value = true
}

const handleSaveProgressFromDetail = async () => {
  savingProgress.value = true
  try {
    const newProgress = taskDetailData.progress
      ? taskDetailData.progress + '\n' + progressForm.progress
      : progressForm.progress
    const res = await request({ url: '/work-task/update-progress', method: 'post', data: { id: progressForm.id, progress: newProgress } })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      taskDetailVisible.value = false
      loadList()
    } else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('更新失败') } finally { savingProgress.value = false }
}

const handleSaveTaskDetail = async () => {
  saving.value = true
  try {
    const res = await request({ url: '/work-task/save', method: 'post', data: { id: taskDetailData.id, completed: taskDetailData.completed, attachments: JSON.stringify(taskDetailData.attachments) } })
    if (res.code === 200) {
      ElMessage.success(taskDetailData.completed === 1 ? '已设为已办' : '已设为待办')
      taskDetailVisible.value = false
      loadList()
    } else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('操作失败') } finally { saving.value = false }
}

const pickDetailTaskFile = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.doc,.docx,.xls,.xlsx,.ppt,.pptx'
  input.multiple = true
  input.onchange = async () => {
    const files = Array.from(input.files)
    for (const file of files) {
      try {
        const fd = new FormData()
        fd.append('file', file)
        const xhr = new XMLHttpRequest()
        const result = await new Promise((resolve, reject) => {
          xhr.open('POST', '/api/upload', true)
          xhr.timeout = 120000
          xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
              try { resolve(JSON.parse(xhr.responseText)) } catch (e) { reject(new Error('解析响应失败')) }
            } else { reject(new Error('HTTP ' + xhr.status)) }
          }
          xhr.onerror = () => reject(new Error('网络错误'))
          xhr.ontimeout = () => reject(new Error('上传超时'))
          xhr.send(fd)
        })
        if (result.code === 200 && result.data) {
          taskDetailData.attachments.push({ url: result.data.url, name: Date.now() + '-' + (result.data.name || file.name) })
        } else { ElMessage.error(result.message || '上传失败') }
      } catch (err) { ElMessage.error('上传失败: ' + err.message) }
    }
  }
  input.click()
}

const handleSaveProgress = async () => {
  savingProgress.value = true
  try {
    const res = await request({ url: '/work-task/update-progress', method: 'post', data: { id: progressForm.id, progress: progressForm.progress } })
    if (res.code === 200) { ElMessage.success('更新成功'); progressDialogVisible.value = false; loadList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('更新失败') } finally { savingProgress.value = false }
}

const openNoteDialog = () => { noteForm.title = ''; noteForm.content = ''; noteForm.attachments = []; noteDialogVisible.value = true }

const pickNoteFile = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.doc,.docx,.xls,.xlsx,.ppt,.pptx'
  input.multiple = true
  input.onchange = async () => {
    const files = Array.from(input.files)
    for (const file of files) {
      try {
        const fd = new FormData()
        fd.append('file', file)
        const xhr = new XMLHttpRequest()
        const result = await new Promise((resolve, reject) => {
          xhr.open('POST', '/api/upload', true)
          xhr.timeout = 120000
          xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
              try { resolve(JSON.parse(xhr.responseText)) } catch (e) { reject(new Error('解析响应失败')) }
            } else { reject(new Error('HTTP ' + xhr.status)) }
          }
          xhr.onerror = () => reject(new Error('网络错误'))
          xhr.ontimeout = () => reject(new Error('上传超时'))
          xhr.send(fd)
        })
        if (result.code === 200 && result.data) {
          noteForm.attachments.push({ url: result.data.url, name: Date.now() + '-' + (result.data.name || file.name) })
        } else { ElMessage.error(result.message || '上传失败') }
      } catch (err) { ElMessage.error('上传失败: ' + err.message) }
    }
  }
  input.click()
}

const removeNoteAttachment = (index) => { noteForm.attachments.splice(index, 1) }

const pickTaskFile = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.doc,.docx,.xls,.xlsx,.ppt,.pptx'
  input.multiple = true
  input.onchange = async () => {
    const files = Array.from(input.files)
    for (const file of files) {
      try {
        const fd = new FormData()
        fd.append('file', file)
        const xhr = new XMLHttpRequest()
        const result = await new Promise((resolve, reject) => {
          xhr.open('POST', '/api/upload', true)
          xhr.timeout = 120000
          xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
              try { resolve(JSON.parse(xhr.responseText)) } catch (e) { reject(new Error('解析响应失败')) }
            } else { reject(new Error('HTTP ' + xhr.status)) }
          }
          xhr.onerror = () => reject(new Error('网络错误'))
          xhr.ontimeout = () => reject(new Error('上传超时'))
          xhr.send(fd)
        })
        if (result.code === 200 && result.data) {
          form.attachments.push({ url: result.data.url, name: Date.now() + '-' + (result.data.name || file.name) })
        } else { ElMessage.error(result.message || '上传失败') }
      } catch (err) { ElMessage.error('上传失败: ' + err.message) }
    }
  }
  input.click()
}

const removeTaskAttachment = (index) => { form.attachments.splice(index, 1) }

const downloadFile = (url, name) => { if (url) { const sep = url.includes('?') ? '&' : '?'; window.open(url + sep + 'name=' + encodeURIComponent(name || ''), '_blank') } }

const handleSaveNote = async () => {
  if (!noteForm.title) { ElMessage.warning('请输入标题'); return }
  savingNote.value = true
  try {
    const data = { title: noteForm.title, content: noteForm.content, attachments: JSON.stringify(noteForm.attachments), userId: userStore.user?.id, userName: userStore.user?.realName || userStore.user?.username }
    const res = await request({ url: '/notebook/save', method: 'post', data })
    if (res.code === 200) { ElMessage.success('保存成功'); noteDialogVisible.value = false; loadNoteList() }
    else { ElMessage.error(res.message) }
  } catch (e) { ElMessage.error('保存失败') } finally { savingNote.value = false }
}

const viewNote = (item) => {
  viewNoteData.title = item.title
  viewNoteData.content = item.content || ''
  viewNoteData.createDate = item.createDate ? (item.createDate + '').split(' ')[0] : ''
  viewNoteData.userName = item.userName || ''
  try { viewNoteData.attachments = item.attachments ? JSON.parse(item.attachments) : [] } catch (e) { viewNoteData.attachments = [] }
  noteViewVisible.value = true
}

// ==================== 建设清单 ====================
const catalogTab = ref('catalog')
const catalogLoading = ref(false)
const catalogSaving = ref(false)
const catalogList = ref([])
const catalogSearch = reactive({ keyword: '' })
const catalogDialogVisible = ref(false)
const catalogViewVisible = ref(false)
const catalogViewData = reactive({ catalogName: '', quoteUrl: '', costUrl: '' })
const catalogFormRef = ref()
const catalogForm = reactive({ id: null, catalogName: '', catalogCode: '', quoteUrl: '', costUrl: '', remark: '' })
const catalogRules = { catalogName: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

const loadCatalogList = async () => {
  catalogLoading.value = true
  try {
    const res = await request({ url: '/product-catalog/list', method: 'get', params: { keyword: catalogSearch.keyword } })
    if (res.code === 200) catalogList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { catalogLoading.value = false }
}

const openCatalogDialog = (row) => {
  if (row) Object.assign(catalogForm, row)
  else Object.assign(catalogForm, { id: null, catalogName: '', catalogCode: '', quoteUrl: '', costUrl: '', remark: '' })
  catalogDialogVisible.value = true
}

const viewCatalogFiles = (row) => {
  Object.assign(catalogViewData, { catalogName: row.catalogName, quoteUrl: row.quoteUrl || '', costUrl: row.costUrl || '' })
  catalogViewVisible.value = true
}

const handleCatalogUpload = async (file, field) => {
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    const res = await request({ url: '/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200 && res.data) { catalogForm[field] = res.data.url; ElMessage.success('上传成功') }
  } catch (e) { ElMessage.error('上传失败') }
}

const handleSaveCatalog = async () => {
  if (catalogFormRef.value) {
    const valid = await catalogFormRef.value.validate().catch(() => false)
    if (!valid) return
  }
  catalogSaving.value = true
  try {
    const res = await request({ url: '/product-catalog/save', method: 'post', data: { ...catalogForm } })
    if (res.code === 200) { ElMessage.success('保存成功'); catalogDialogVisible.value = false; loadCatalogList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { catalogSaving.value = false }
}

const handleDeleteCatalog = async (id) => {
  try {
    const res = await request({ url: `/product-catalog/delete/${id}`, method: 'delete' })
    if (res.code === 200) { ElMessage.success('删除成功'); loadCatalogList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

// ==================== 物料成本 ====================
const materialLoading = ref(false)
const materialSaving = ref(false)
const materialList = ref([])
const materialSearch = reactive({ keyword: '' })
const materialDialogVisible = ref(false)
const materialForm = reactive({
  id: null, category: '', name: '', model: '', specification: '',
  parameters: '', manufacturer: '', contact: '', cost: 0, marketPrice: 0
})

const loadMaterialList = async () => {
  materialLoading.value = true
  try {
    const res = await getMaterialCostList({ keyword: materialSearch.keyword })
    if (res.code === 200) materialList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { materialLoading.value = false }
}

const openMaterialDialog = (row) => {
  if (row) Object.assign(materialForm, row)
  else Object.assign(materialForm, { id: null, category: '', name: '', model: '', specification: '', parameters: '', manufacturer: '', contact: '', cost: 0, marketPrice: 0 })
  materialDialogVisible.value = true
}

const handleSaveMaterial = async () => {
  materialSaving.value = true
  try {
    const res = await saveMaterialCost({ ...materialForm })
    if (res.code === 200) { ElMessage.success('保存成功'); materialDialogVisible.value = false; loadMaterialList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { materialSaving.value = false }
}

const handleDeleteMaterial = async (id) => {
  try {
    const res = await deleteMaterialCost(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadMaterialList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('保存失败') }
}

// ==================== 报价 ====================
const quoteLoading = ref(false)
const quoteSaving = ref(false)
const quoteList = ref([])
const quoteSearch = reactive({ keyword: '' })
const quoteDialogVisible = ref(false)
const quoteFormRef = ref()
const quoteForm = reactive({
  id: null, projectNo: '', projectName: '', customerName: '',
  quoteUnit: '', quoteAmount: null, quoteDate: '', remark: ''
})
const quoteRules = { projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }] }

const quoteItemsVisible = ref(false)
const quoteItemFormVisible = ref(false)
const quoteCurrentProject = reactive({ id: null, projectName: '' })
const quoteItemList = ref([])
const quoteItemForm = reactive({
  id: null, projectId: null, itemNo: 1, itemType: '', model: '', specification: '',
  parameters: '', unit: '', quantity: 0, unitPrice: 0, remark: ''
})

const loadQuoteList = async () => {
  quoteLoading.value = true
  try {
    const res = await getQuoteProjectList({ keyword: quoteSearch.keyword })
    if (res.code === 200) quoteList.value = res.data || []
  } catch (e) { console.error(e) }
  finally { quoteLoading.value = false }
}

const openQuoteDialog = (row) => {
  if (row) Object.assign(quoteForm, row)
  else Object.assign(quoteForm, { id: null, projectNo: '', projectName: '', customerName: '', quoteUnit: '', quoteAmount: null, quoteDate: '', remark: '' })
  quoteDialogVisible.value = true
}

const handleSaveQuote = async () => {
  if (quoteFormRef.value) {
    const valid = await quoteFormRef.value.validate().catch(() => false)
    if (!valid) return
  }
  quoteSaving.value = true
  try {
    const res = await saveQuoteProject({ ...quoteForm })
    if (res.code === 200) { ElMessage.success('保存成功'); quoteDialogVisible.value = false; loadQuoteList() }
    else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { quoteSaving.value = false }
}

const handleDeleteQuote = async (id) => {
  try {
    const res = await deleteQuoteProject(id)
    if (res.code === 200) { ElMessage.success('删除成功'); loadQuoteList() }
    else ElMessage.error(res.message || '删除失败')
  } catch (e) { ElMessage.error('删除失败') }
}

const openQuoteItemsDialog = async (row) => {
  quoteCurrentProject.id = row.id
  quoteCurrentProject.projectName = row.projectName
  try {
    const res = await getQuoteItems(row.id)
    if (res.code === 200) quoteItemList.value = res.data || []
  } catch (e) { console.error(e) }
  quoteItemsVisible.value = true
}

const openQuoteItemForm = (row) => {
  if (row) Object.assign(quoteItemForm, row)
  else Object.assign(quoteItemForm, { id: null, projectId: quoteCurrentProject.id, itemNo: quoteItemList.value.length + 1, itemType: '', model: '', specification: '', parameters: '', unit: '', quantity: 0, unitPrice: 0, remark: '' })
  quoteItemFormVisible.value = true
}

const handleSaveQuoteItem = async () => {
  quoteSaving.value = true
  try {
    const data = { ...quoteItemForm, projectId: quoteCurrentProject.id }
    data.subtotal = data.quantity * data.unitPrice
    const res = await saveQuoteItem(data)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      quoteItemFormVisible.value = false
      const res2 = await getQuoteItems(quoteCurrentProject.id)
      if (res2.code === 200) quoteItemList.value = res2.data || []
    } else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
  finally { quoteSaving.value = false }
}

const handleDeleteQuoteItem = async (id) => {
  try {
    const res = await deleteQuoteItem(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      const res2 = await getQuoteItems(quoteCurrentProject.id)
      if (res2.code === 200) quoteItemList.value = res2.data || []
    } else ElMessage.error(res.message || '保存失败')
  } catch (e) { ElMessage.error('保存失败') }
}

const onCatalogTabChange = (tab) => {
  if (tab === 'catalog' && !catalogList.value.length) loadCatalogList()
  if (tab === 'material' && !materialList.value.length) loadMaterialList()
  if (tab === 'quote' && !quoteList.value.length) loadQuoteList()
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  loadList()
  loadNoteList()
  if (userStore.canAdd('workbench')) { loadUserList() }
  loadCatalogList()
})

onBeforeUnmount(() => { window.removeEventListener('resize', checkMobile) })
</script>

<style scoped>
.workbench-container { padding: 8px; }
.module-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.module-section { border: 1px solid #ebeef5; border-radius: 8px; overflow: hidden; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
.module-header { display: flex; justify-content: space-between; align-items: center; padding: 12px 16px; }
.module-title { font-size: 15px; font-weight: 600; }
.header-actions { display: flex; align-items: center; }
.upload-area { display: flex; align-items: center; gap: 8px; }
.attachment-list { margin-top: 8px; }
.attachment-item { display: flex; align-items: center; gap: 6px; padding: 4px 0; }
.attachment-name { font-size: 13px; color: #606266; }

/* 待办事务 - 蓝紫色 */
.task-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.task-header :deep(.el-button) { color: #fff; }

/* 记事本 - 青绿色 */
.note-header { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); color: #fff; }
.note-header :deep(.el-button) { color: #fff; }

.module-body { padding: 8px; height: 275px; overflow-y: auto; display: flex; flex-direction: column; }
.item-card { padding: 10px 12px; border-bottom: 1px solid #f0f0f0; }
.item-card:last-child { border-bottom: none; }
.item-row { display: flex; align-items: center; gap: 8px; }
.item-index { font-size: 13px; color: #9ca3af; min-width: 24px; }
.item-title { font-size: 14px; color: #1f2937; width: 30%; flex-shrink: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-title.clickable { cursor: pointer; color: #409eff; }
.item-title.clickable:hover { text-decoration: underline; }
.item-date { font-size: 12px; color: #9ca3af; white-space: nowrap; }
.item-user { font-size: 12px; color: #9ca3af; white-space: nowrap; }
.item-content-text { font-size: 13px; color: #6b7280; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; min-width: 0; }
.empty-tip { padding: 20px; }
.more-link { text-align: right; padding: 8px 12px 4px; margin-top: auto; }
.note-view-content { white-space: pre-wrap; word-break: break-word; font-size: 14px; line-height: 1.8; color: #374151; }
.task-detail-info { font-size: 14px; }
.detail-row { margin-bottom: 8px; display: flex; gap: 4px; }
.detail-label { color: #9ca3af; min-width: 70px; flex-shrink: 0; }
:deep(.task-detail-dialog .el-dialog__header) { padding: 0; margin: 0; }
:deep(.task-detail-dialog .el-dialog__body) { padding: 0; }
:deep(.task-detail-dialog .el-dialog__headerbtn) { color: #fff; top: 10px; right: 14px; font-size: 18px; }
:deep(.task-detail-dialog .el-dialog__headerbtn:hover) { color: rgba(255,255,255,0.8); }
:deep(.task-detail-dialog .el-dialog) { border-radius: 10px; overflow: hidden; }
.dialog-task-header { padding: 14px 20px; }
.detail-card { border-top: none; }
.detail-card :deep(.el-descriptions) { border-top: none; border-radius: 0; }
.detail-card :deep(.el-descriptions__body) { background: #fff; }
:deep(.note-detail-dialog .el-descriptions__label) { width: 15% !important; min-width: 15% !important; text-align: center !important; background: #f8f9fb !important; font-weight: 500 !important; color: #606266 !important; }
:deep(.task-detail-dialog .el-descriptions__label) { width: 15% !important; min-width: 15% !important; text-align: center !important; background: #f8f9fb !important; font-weight: 500 !important; color: #606266 !important; }
.reply-section { padding: 16px 20px; background: #fafbfc; }
.reply-label { display: block; font-size: 14px; font-weight: 500; color: #606266; margin-bottom: 8px; }
:deep(.note-detail-dialog .el-dialog__header) { padding: 0; margin: 0; }
:deep(.note-detail-dialog .el-dialog__body) { padding: 0; }
:deep(.note-detail-dialog .el-dialog__headerbtn) { color: #fff; top: 10px; right: 14px; font-size: 18px; }
:deep(.note-detail-dialog .el-dialog__headerbtn:hover) { color: rgba(255,255,255,0.8); }
:deep(.note-detail-dialog .el-dialog) { border-radius: 10px; overflow: hidden; }
.dialog-note-header { padding: 14px 20px; }
.catalog-section { margin-top: 12px; }
.tab-action-bar { display: flex; gap: 8px; margin-bottom: 12px; align-items: center; }
:deep(.catalog-section .el-tabs--border-card) { border: 1px solid #ebeef5; box-shadow: 0 2px 8px rgba(0,0,0,0.04); border-radius: 8px; overflow: hidden; }
:deep(.catalog-section .el-tabs--border-card .el-tabs__header) { border-radius: 8px 8px 0 0; }
.table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }

@media (max-width: 767px) {
  .workbench-container { padding: 4px; }
  .module-grid { grid-template-columns: 1fr; gap: 12px; }
}
</style>
