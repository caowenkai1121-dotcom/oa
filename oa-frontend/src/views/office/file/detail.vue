<template>
  <div class="file-detail-page">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="left">
        <el-button @click="handleBack">
          <el-icon><Back /></el-icon>返回
        </el-button>
        <div class="file-info">
          <el-icon :size="24" :color="getFileIconColor(fileInfo.fileExt)">
            <component :is="getFileIcon(fileInfo.fileExt)" />
          </el-icon>
          <span class="file-name">{{ fileInfo.fileName }}</span>
          <el-tag v-if="fileInfo.fileExt" size="small">{{ fileInfo.fileExt?.toUpperCase() }}</el-tag>
        </div>
      </div>
      <div class="right">
        <el-button type="primary" @click="handleSave" :loading="saving" v-if="canEdit">
          <el-icon><Check /></el-icon>保存
        </el-button>
        <el-button @click="handleDownload">
          <el-icon><Download /></el-icon>下载
        </el-button>
        <el-button @click="showVersions = true">
          <el-icon><Clock /></el-icon>版本
        </el-button>
        <el-button @click="showShare = true">
          <el-icon><Share /></el-icon>分享
        </el-button>
        <el-button @click="showPermission = true" v-if="isOwner">
          <el-icon><Lock /></el-icon>权限
        </el-button>
      </div>
    </div>

    <!-- 文件内容区域 -->
    <div class="content-wrapper">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="loading-icon" :size="48"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <!-- 图片预览 -->
      <div v-else-if="previewType === 'image'" class="preview-image">
        <el-image :src="previewUrl" fit="contain" style="max-width: 100%; max-height: calc(100vh - 150px);" :preview-src-list="[previewUrl]" />
      </div>

      <!-- PDF预览 -->
      <div v-else-if="previewType === 'pdf'" class="preview-pdf">
        <iframe :src="previewUrl" style="width: 100%; height: calc(100vh - 150px); border: none;" />
      </div>

      <!-- Excel编辑 -->
      <div v-else-if="previewType === 'excel'" class="editor-container">
        <div ref="spreadsheetRef" class="spreadsheet-editor"></div>
      </div>

      <!-- Word预览 -->
      <div v-else-if="previewType === 'word'" class="word-preview-container">
        <div v-if="wordLoading" class="loading-container">
          <el-icon class="loading-icon" :size="32"><Loading /></el-icon>
          <p>正在解析文档...</p>
        </div>
        <div v-else-if="wordError" class="error-container">
          <el-icon :size="48"><WarningFilled /></el-icon>
          <h3>无法预览文档</h3>
          <p>{{ wordError }}</p>
          <el-button type="primary" @click="handleDownload">下载文件查看</el-button>
        </div>
        <div v-else class="word-content" v-html="wordHtml"></div>
      </div>

      <!-- PPT预览（提示下载） -->
      <div v-else-if="previewType === 'ppt'" class="unsupported-file">
        <el-icon :size="64" color="#e6a23c"><Document /></el-icon>
        <h3>PPT 文档</h3>
        <p>{{ fileInfo.fileName }}</p>
        <p class="file-size">{{ formatFileSize(fileInfo.fileSize) }}</p>
        <el-button type="primary" @click="handleDownload">下载文件</el-button>
      </div>

      <!-- 文本编辑 -->
      <div v-else-if="previewType === 'text'" class="editor-container">
        <el-input
          v-if="canEdit"
          v-model="textContent"
          type="textarea"
          :autosize="{ minRows: 20, maxRows: 40 }"
          placeholder="请输入内容..."
        />
        <div v-else class="text-preview" v-html="textPreviewHtml" />
      </div>

      <!-- 其他文件类型 -->
      <div v-else class="unsupported-file">
        <el-icon :size="64" color="#909399"><Document /></el-icon>
        <h3>{{ fileInfo.fileName }}</h3>
        <p>该文件类型暂不支持在线预览</p>
        <el-button type="primary" @click="handleDownload">下载文件</el-button>
      </div>
    </div>

    <!-- 版本历史抽屉 -->
    <el-drawer v-model="showVersions" title="版本历史" size="450px">
      <el-table :data="versionList" v-loading="versionLoading">
        <el-table-column prop="version" label="版本" width="80">
          <template #default="{ row }">
            <el-tag>v{{ row.version }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="操作人" width="90" />
        <el-table-column prop="remark" label="说明" min-width="120" />
        <el-table-column prop="createTime" label="时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-if="row.id !== 0" type="primary" link @click="handleRollback(row)">回滚</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <!-- 分享对话框 -->
    <el-dialog v-model="showShare" title="分享文件" width="550px">
      <el-tabs v-model="shareTab">
        <el-tab-pane label="分享给用户" name="user">
          <el-form label-width="80px">
            <el-form-item label="分享给">
              <el-select v-model="shareUserId" placeholder="请选择用户" filterable style="width: 100%">
                <el-option v-for="user in userOptions" :key="user.id" :label="user.realName" :value="user.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="权限">
              <el-select v-model="sharePermission" style="width: 100%">
                <el-option label="仅查看" :value="1" />
                <el-option label="可编辑" :value="2" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="创建链接" name="link">
          <el-form label-width="80px">
            <el-form-item label="权限">
              <el-select v-model="linkPermission" style="width: 100%">
                <el-option label="仅查看" :value="1" />
                <el-option label="可编辑" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="有效期">
              <el-select v-model="linkExpireDays" style="width: 100%" placeholder="请选择有效期">
                <el-option label="永久有效" :value="0" />
                <el-option label="1天" :value="1" />
                <el-option label="7天" :value="7" />
                <el-option label="30天" :value="30" />
              </el-select>
            </el-form-item>
            <el-form-item label="访问密码">
              <el-input v-model="linkPassword" placeholder="留空则不需要密码" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="分享记录" name="records">
          <el-table :data="shareRecords" v-loading="shareRecordsLoading" max-height="300">
            <el-table-column prop="targetUserId" label="分享用户" width="100" />
            <el-table-column prop="shareCode" label="分享码" width="100" />
            <el-table-column label="权限" width="80">
              <template #default="{ row }">
                {{ row.permission === 1 ? '查看' : row.permission === 2 ? '编辑' : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button type="danger" link @click="handleCancelShare(row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="showShare = false">取消</el-button>
        <el-button v-if="shareTab === 'user'" type="primary" @click="submitShare">确定分享</el-button>
        <el-button v-if="shareTab === 'link'" type="primary" @click="createShareLink">创建链接</el-button>
      </template>
    </el-dialog>

    <!-- 分享链接结果对话框 -->
    <el-dialog v-model="showShareLink" title="分享链接" width="450px">
      <el-form label-width="80px">
        <el-form-item label="分享链接">
          <el-input v-model="shareLinkResult.url" readonly>
            <template #append>
              <el-button @click="copyShareLink">复制</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item v-if="shareLinkResult.password" label="访问密码">
          <el-input v-model="shareLinkResult.password" readonly>
            <template #append>
              <el-button @click="copyPassword">复制</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item v-if="shareLinkResult.expireTime" label="过期时间">
          <span>{{ shareLinkResult.expireTime }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="showShareLink = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 权限设置对话框 -->
    <el-dialog v-model="showPermission" title="权限设置" width="450px">
      <el-form label-width="80px">
        <el-form-item label="公开设置">
          <el-switch
            v-model="permissionForm.isPublic"
            :active-value="1"
            :inactive-value="0"
            active-text="公开"
            inactive-text="私有"
          />
        </el-form-item>
        <el-form-item label="默认权限">
          <el-select v-model="permissionForm.permission" style="width: 100%">
            <el-option label="仅查看" :value="1" />
            <el-option label="可编辑" :value="2" />
            <el-option label="完全控制" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPermission = false">取消</el-button>
        <el-button type="primary" @click="savePermission">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, Check, Download, Clock, Share, Lock, Document, Picture, VideoCamera, Headset, Loading, WarningFilled } from '@element-plus/icons-vue'
import {
  getFilePreview, getFileDetail, getFileVersions, rollbackFileVersion, setFilePermission,
  createShareLink as createShareLinkApi, getDownloadUrl, getPreviewUrl, shareFile, getShareRecords, cancelShare
} from '@/api/file'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/format'
import { getUserPage } from '@/api/user'

// Excel 编辑器相关
import Spreadsheet from 'x-data-spreadsheet'
import 'x-data-spreadsheet/dist/xspreadsheet.css'
import * as XLSX from 'xlsx'
import { stox, xtos } from '@/utils/spreadsheet'

// Word 预览相关
import mammoth from 'mammoth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const fileId = computed(() => route.params.id)

const loading = ref(true)
const saving = ref(false)
const fileInfo = ref({})
const previewUrl = ref('')
const previewType = ref('')
const textContent = ref('')
const textPreviewHtml = ref('')
const contentChanged = ref(false)

const showVersions = ref(false)
const showShare = ref(false)
const showPermission = ref(false)
const showShareLink = ref(false)
const versionList = ref([])
const versionLoading = ref(false)

// 分享相关
const shareTab = ref('user')
const shareUserId = ref(null)
const sharePermission = ref(1)
const linkPermission = ref(1)
const linkExpireDays = ref(0)
const linkPassword = ref('')
const shareRecords = ref([])
const shareRecordsLoading = ref(false)
const userOptions = ref([])

const shareLinkResult = ref({
  url: '',
  password: '',
  expireTime: ''
})

const permissionForm = reactive({
  isPublic: 0,
  permission: 1
})

// Excel 编辑器
const spreadsheetRef = ref(null)
let spreadsheetInstance = null

// Word 预览
const wordLoading = ref(false)
const wordError = ref('')
const wordHtml = ref('')

const isOwner = computed(() => fileInfo.value.ownerId === userStore.userId)
const canEdit = computed(() => isOwner.value || fileInfo.value.permission >= 2)

// 文件类型判断
const isImageFile = (ext) => ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext?.toLowerCase())
const isPdfFile = (ext) => ext?.toLowerCase() === 'pdf'
const isExcelFile = (ext) => ['xls', 'xlsx'].includes(ext?.toLowerCase())
const isWordFile = (ext) => ['doc', 'docx'].includes(ext?.toLowerCase())
const isPptFile = (ext) => ['ppt', 'pptx'].includes(ext?.toLowerCase())
const isTextFile = (ext) => ['txt', 'md', 'json', 'xml', 'html', 'css', 'js', 'ts', 'vue', 'java', 'py', 'sql'].includes(ext?.toLowerCase())

// 获取文件图标
const getFileIcon = (ext) => {
  if (isImageFile(ext)) return Picture
  if (isPdfFile(ext)) return Document
  if (isExcelFile(ext)) return Document
  if (isWordFile(ext)) return Document
  if (isPptFile(ext)) return Document
  const videoExts = ['mp4', 'avi', 'mov', 'mkv', 'flv']
  const audioExts = ['mp3', 'wav', 'flac', 'aac']
  if (videoExts.includes(ext?.toLowerCase())) return VideoCamera
  if (audioExts.includes(ext?.toLowerCase())) return Headset
  return Document
}

// 获取文件图标颜色
const getFileIconColor = (ext) => {
  const colorMap = {
    pdf: '#f56c6c',
    doc: '#409eff', docx: '#409eff',
    xls: '#67c23a', xlsx: '#67c23a',
    ppt: '#e6a23c', pptx: '#e6a23c',
    jpg: '#909399', jpeg: '#909399', png: '#909399',
    zip: '#909399', rar: '#909399'
  }
  return colorMap[ext?.toLowerCase()] || '#606266'
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  while (bytes >= 1024 && i < units.length - 1) {
    bytes /= 1024
    i++
  }
  return `${bytes.toFixed(2)} ${units[i]}`
}

const handleBack = () => {
  if (contentChanged.value) {
    ElMessageBox.confirm('内容已修改，是否保存？', '提示', {
      confirmButtonText: '保存',
      cancelButtonText: '不保存',
      type: 'warning'
    }).then(() => {
      handleSave()
    }).catch(() => {
      router.back()
    })
  } else {
    router.back()
  }
}

const loadFileInfo = async () => {
  loading.value = true
  try {
    // 获取文件详情（包含 ownerId 等完整信息）
    const detailRes = await getFileDetail(fileId.value)
    fileInfo.value = detailRes.data

    // 获取预览信息
    const res = await getFilePreview(fileId.value)
    previewUrl.value = getPreviewUrl(fileId.value)

    // 初始化权限表单
    permissionForm.isPublic = detailRes.data.isPublic || 0
    permissionForm.permission = detailRes.data.permission || 1

    const ext = res.data.fileExt?.toLowerCase()
    if (isImageFile(ext)) {
      previewType.value = 'image'
    } else if (isPdfFile(ext)) {
      previewType.value = 'pdf'
    } else if (isExcelFile(ext)) {
      previewType.value = 'excel'
      // 先设置 loading 为 false，让模板渲染 Excel 容器
      loading.value = false
      await nextTick()
      await loadExcelContent()
      return // 提前返回，避免 finally 中再次设置 loading
    } else if (isWordFile(ext)) {
      previewType.value = 'word'
      loading.value = false
      await loadWordContent()
      return
    } else if (isPptFile(ext)) {
      previewType.value = 'ppt'
    } else if (isTextFile(ext)) {
      previewType.value = 'text'
      if (res.data.content) {
        textContent.value = res.data.content
        textPreviewHtml.value = `<pre style="white-space: pre-wrap; word-break: break-word;">${res.data.content}</pre>`
      }
    } else {
      previewType.value = 'other'
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('加载文件失败')
  } finally {
    loading.value = false
  }
}

// 加载 Excel 内容
const loadExcelContent = async () => {
  try {
    const downloadUrl = getDownloadUrl(fileId.value, true)
    const response = await fetch(downloadUrl)

    if (!response.ok) {
      throw new Error(`下载文件失败: ${response.status}`)
    }

    const arrayBuffer = await response.arrayBuffer()
    if (arrayBuffer.byteLength === 0) {
      throw new Error('文件内容为空')
    }

    const data = new Uint8Array(arrayBuffer)
    const workbook = XLSX.read(data, { type: 'array', cellStyles: true, cellNF: true })

    if (spreadsheetRef.value) {
      spreadsheetRef.value.innerHTML = ''
      const sheetData = stox(workbook)

      spreadsheetInstance = new Spreadsheet(spreadsheetRef.value, {
        mode: canEdit.value ? 'edit' : 'read',
        showToolbar: canEdit.value,
        showGrid: true,
        showContextmenu: canEdit.value,
        view: {
          height: () => document.documentElement.clientHeight - 150,
          width: () => document.documentElement.clientWidth - 60
        },
        row: { len: 100, height: 25 },
        col: { len: 26, width: 100, indexWidth: 60, minWidth: 60 }
      }).loadData(sheetData)
    }
  } catch (e) {
    console.error('Excel load error:', e)
    ElMessage.error('加载 Excel 内容失败: ' + (e.message || e))
  }
}

// 加载 Word 内容
const loadWordContent = async () => {
  wordLoading.value = true
  wordError.value = ''
  try {
    const downloadUrl = getDownloadUrl(fileId.value, true)
    const response = await fetch(downloadUrl)

    if (!response.ok) {
      throw new Error('下载文件失败')
    }

    const arrayBuffer = await response.arrayBuffer()
    const result = await mammoth.convertToHtml({ arrayBuffer })
    wordHtml.value = result.value

    if (result.messages.length > 0) {
      console.log('Mammoth warnings:', result.messages)
    }
  } catch (e) {
    console.error('Word conversion error:', e)
    wordError.value = e.message || '无法解析文档内容'
  } finally {
    wordLoading.value = false
  }
}

const handleSave = async () => {
  if (previewType.value === 'excel') {
    await saveExcelContent()
  } else if (previewType.value === 'text') {
    await saveTextContent()
  }
}

const saveTextContent = async () => {
  saving.value = true
  try {
    const { updateFileContent } = await import('@/api/file')
    await updateFileContent(fileId.value, textContent.value)
    contentChanged.value = false
    ElMessage.success('保存成功')
    loadVersions()
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const saveExcelContent = async () => {
  if (!spreadsheetInstance) {
    ElMessage.error('编辑器未初始化')
    return
  }

  saving.value = true
  try {
    const sheetData = spreadsheetInstance.getData()
    console.log('Sheet data:', sheetData) // 调试日志

    const workbook = xtos(sheetData)
    console.log('Workbook:', workbook) // 调试日志

    const excelBuffer = XLSX.write(workbook, { bookType: 'xlsx', type: 'array' })

    const blob = new Blob([excelBuffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const formData = new FormData()
    // 确保文件名包含 .xlsx 扩展名
    let fileName = fileInfo.value.fileName || 'spreadsheet.xlsx'
    if (!fileName.toLowerCase().endsWith('.xlsx')) {
      fileName = fileName + '.xlsx'
    }
    formData.append('file', blob, fileName)

    const response = await fetch(`/api/file/upload?folderId=${fileInfo.value.folderId || 0}&updateId=${fileId.value}`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${userStore.token}` },
      body: formData
    })

    const result = await response.json()
    if (result.code === 200) {
      ElMessage.success('保存成功')
      loadVersions()
    } else {
      ElMessage.error(result.message || '保存失败')
    }
  } catch (e) {
    console.error('Excel save error:', e)
    ElMessage.error('保存失败: ' + (e.message || e))
  } finally {
    saving.value = false
  }
}

const handleDownload = () => {
  window.open(getDownloadUrl(fileId.value), '_blank')
}

const loadVersions = async () => {
  versionLoading.value = true
  try {
    const res = await getFileVersions(fileId.value)
    versionList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    versionLoading.value = false
  }
}

const handleRollback = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要回滚到版本 v${row.version} 吗？`, '提示', { type: 'warning' })
    await rollbackFileVersion(fileId.value, row.version)
    ElMessage.success('回滚成功')
    showVersions.value = false
    loadFileInfo()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 分享相关方法
const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadShareRecords = async () => {
  shareRecordsLoading.value = true
  try {
    const res = await getShareRecords(fileId.value)
    shareRecords.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    shareRecordsLoading.value = false
  }
}

const submitShare = async () => {
  if (!shareUserId.value) {
    ElMessage.warning('请选择分享用户')
    return
  }
  try {
    await shareFile({
      fileId: fileId.value,
      targetUserId: shareUserId.value,
      permission: sharePermission.value
    })
    ElMessage.success('分享成功')
    loadShareRecords()
    shareUserId.value = null
  } catch (e) {
    console.error(e)
  }
}

const createShareLink = async () => {
  try {
    const res = await createShareLinkApi({
      fileId: fileId.value,
      permission: linkPermission.value,
      expireDays: linkExpireDays.value,
      password: linkPassword.value || null
    })
    shareLinkResult.value = {
      url: `${window.location.origin}/file/share/${res.data.shareCode}`,
      password: linkPassword.value || '',
      expireTime: res.data.expireTime || '永久有效'
    }
    showShare.value = false
    showShareLink.value = true
  } catch (e) {
    console.error(e)
  }
}

const copyShareLink = () => {
  navigator.clipboard.writeText(shareLinkResult.value.url)
  ElMessage.success('链接已复制到剪贴板')
}

const copyPassword = () => {
  navigator.clipboard.writeText(shareLinkResult.value.password)
  ElMessage.success('密码已复制到剪贴板')
}

const handleCancelShare = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消此分享吗？', '提示', { type: 'warning' })
    await cancelShare(row.id)
    ElMessage.success('已取消分享')
    loadShareRecords()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const savePermission = async () => {
  try {
    await setFilePermission(fileId.value, permissionForm)
    ElMessage.success('权限设置成功')
    showPermission.value = false
  } catch (e) {
    console.error(e)
  }
}

// 监听分享对话框打开
const handleShareOpen = () => {
  shareTab.value = 'user'
  shareUserId.value = null
  sharePermission.value = 1
  linkPermission.value = 1
  linkExpireDays.value = 0
  linkPassword.value = ''
  loadShareRecords()
}

onMounted(() => {
  loadFileInfo()
  loadVersions()
  loadUsers()
})

onUnmounted(() => {
  if (spreadsheetInstance) {
    spreadsheetInstance = null
  }
})

// 监听 showShare 变化
import { watch } from 'vue'
watch(showShare, (val) => {
  if (val) handleShareOpen()
})
</script>

<style scoped>
.file-detail-page {
  height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.toolbar {
  background: #fff;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.toolbar .left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.toolbar .file-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.toolbar .file-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.toolbar .right {
  display: flex;
  gap: 10px;
}

.content-wrapper {
  flex: 1;
  padding: 20px;
  overflow: auto;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: #909399;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.preview-image {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 500px;
}

.preview-pdf {
  width: 100%;
}

.editor-container {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 150px);
}

.spreadsheet-editor {
  width: 100%;
  height: calc(100vh - 200px);
}

.word-preview-container {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: calc(100vh - 150px);
}

.word-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 60px;
}

.word-content :deep(p) {
  margin: 0 0 12px 0;
  line-height: 1.6;
}

.word-content :deep(h1) {
  font-size: 24px;
  margin: 20px 0 10px;
}

.word-content :deep(h2) {
  font-size: 20px;
  margin: 18px 0 10px;
}

.word-content :deep(h3) {
  font-size: 16px;
  margin: 16px 0 10px;
}

.word-content :deep(ul),
.word-content :deep(ol) {
  margin: 10px 0;
  padding-left: 30px;
}

.word-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 15px 0;
}

.word-content :deep(th),
.word-content :deep(td) {
  border: 1px solid #ddd;
  padding: 8px 12px;
  text-align: left;
}

.word-content :deep(th) {
  background: #f5f5f5;
}

.word-content :deep(img) {
  max-width: 100%;
  height: auto;
}

.text-preview {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.8;
  font-size: 14px;
  color: #303133;
}

.unsupported-file {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  background: #fff;
  border-radius: 8px;
}

.unsupported-file h3 {
  margin: 20px 0 10px;
  color: #303133;
}

.unsupported-file p {
  color: #909399;
  margin-bottom: 10px;
}

.unsupported-file .file-size {
  color: #c0c4cc;
  font-size: 14px;
}
</style>
