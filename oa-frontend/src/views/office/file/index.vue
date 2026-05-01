<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧文件夹树 -->
      <el-col :span="5">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>文件目录</span>
              <el-button type="primary" link @click="handleNewFolder">
                <el-icon><FolderAdd /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="folder-tree">
            <div
              class="folder-item"
              :class="{ active: currentFolder === 'my' }"
              @click="currentFolder = 'my'"
            >
              <el-icon><Folder /></el-icon>
              <span>我的文件</span>
              <el-badge :value="myFileCount" :max="99" class="folder-badge" v-if="myFileCount > 0" />
            </div>
            <div
              class="folder-item"
              :class="{ active: currentFolder === 'public' }"
              @click="currentFolder = 'public'"
            >
              <el-icon><FolderOpened /></el-icon>
              <span>公共文件</span>
            </div>
            <div
              class="folder-item"
              :class="{ active: currentFolder === 'shared' }"
              @click="currentFolder = 'shared'"
            >
              <el-icon><Share /></el-icon>
              <span>分享给我</span>
              <el-badge :value="sharedFileCount" :max="99" class="folder-badge" v-if="sharedFileCount > 0" />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧文件列表 -->
      <el-col :span="19">
        <el-card>
          <!-- 操作栏 -->
          <div class="table-bar">
            <div>
              <el-button type="primary" @click="handleUpload">
                <el-icon><Upload /></el-icon>上传文件
              </el-button>
              <el-input
                v-model="searchKeyword"
                placeholder="搜索文件名"
                clearable
                style="width: 220px; margin-left: 15px;"
                @keyup.enter="handleSearch"
                @clear="handleSearch"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
                <template #append>
                  <el-button @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </div>
            <div class="view-toggle">
              <el-radio-group v-model="viewMode" size="small">
                <el-radio-button value="list">
                  <el-icon><List /></el-icon>
                </el-radio-button>
                <el-radio-button value="grid">
                  <el-icon><Grid /></el-icon>
                </el-radio-button>
              </el-radio-group>
            </div>
          </div>

          <!-- 列表视图 -->
          <el-table v-if="viewMode === 'list'" :data="fileList" v-loading="loading" border stripe>
            <el-table-column prop="fileName" label="文件名" min-width="280">
              <template #default="{ row }">
                <div class="file-name file-name-link" @click="handleOpenFile(row)">
                  <el-icon :size="24" :color="getFileIconColor(row.fileExt)">
                    <component :is="getFileIcon(row.fileExt)" />
                  </el-icon>
                  <div class="file-info">
                    <span class="name">{{ row.fileName }}</span>
                    <span class="meta">{{ formatFileSize(row.fileSize) }} · {{ formatDateTime(row.createTime) }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="ownerName" label="上传者" width="100" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isPublic === 1" type="success" size="small">公开</el-tag>
                <el-tag v-else type="info" size="small">私有</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-dropdown trigger="click">
                  <el-button type="primary" link>
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="handleOpenFile(row)">
                        <el-icon><View /></el-icon>查看/编辑
                      </el-dropdown-item>
                      <el-dropdown-item @click="handleDownload(row)">
                        <el-icon><Download /></el-icon>下载
                      </el-dropdown-item>
                      <el-dropdown-item divided @click="handleShare(row)">
                        <el-icon><Share /></el-icon>分享
                      </el-dropdown-item>
                      <el-dropdown-item v-if="canDelete(row)" @click="handleDelete(row)">
                        <el-icon><Delete /></el-icon>删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>

          <!-- 网格视图 -->
          <div v-else class="file-grid" v-loading="loading">
            <div
              v-for="file in fileList"
              :key="file.id"
              class="file-card"
              @click="handleOpenFile(file)"
            >
              <div class="file-icon">
                <el-icon :size="48" :color="getFileIconColor(file.fileExt)">
                  <component :is="getFileIcon(file.fileExt)" />
                </el-icon>
              </div>
              <div class="file-name-grid">{{ file.fileName }}</div>
              <div class="file-meta-grid">{{ formatFileSize(file.fileSize) }}</div>
            </div>
          </div>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadFiles"
            @current-change="loadFiles"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 上传对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传文件" width="500px">
      <el-upload
        ref="uploadRef"
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :before-upload="beforeUpload"
        :auto-upload="false"
        drag
        multiple
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持所有类型文件，单个文件大小不超过50MB
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpload">开始上传</el-button>
      </template>
    </el-dialog>

    <!-- 分享对话框 -->
    <el-dialog v-model="shareDialogVisible" title="分享文件" width="550px">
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
        <el-button @click="shareDialogVisible = false">取消</el-button>
        <el-button v-if="shareTab === 'user'" type="primary" @click="submitShare">确定分享</el-button>
        <el-button v-if="shareTab === 'link'" type="primary" @click="submitCreateLink">创建链接</el-button>
      </template>
    </el-dialog>

    <!-- 分享链接结果对话框 -->
    <el-dialog v-model="shareLinkDialogVisible" title="分享链接" width="450px">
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
        <el-button type="primary" @click="shareLinkDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Folder, FolderOpened, FolderAdd, Upload, UploadFilled, Document, Picture, VideoCamera, Headset, Share,
  Download, Delete, MoreFilled, View, Search, List, Grid
} from '@element-plus/icons-vue'
import {
  getMyFiles, getPublicFiles, getSharedFiles, deleteFile, shareFile, createShareLink,
  getShareRecords, cancelShare, getDownloadUrl
} from '@/api/file'
import { getUserPage } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { formatDateTime, formatFileSize } from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const currentFolder = ref('my')
const fileList = ref([])
const total = ref(0)
const searchKeyword = ref('')
const uploadDialogVisible = ref(false)
const shareDialogVisible = ref(false)
const shareLinkDialogVisible = ref(false)
const currentFile = ref(null)
const userOptions = ref([])
const uploadRef = ref(null)
const viewMode = ref('list')
const myFileCount = ref(0)
const sharedFileCount = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 分享相关
const shareTab = ref('user')
const shareUserId = ref(null)
const sharePermission = ref(1)
const linkPermission = ref(1)
const linkExpireDays = ref(0)
const linkPassword = ref('')
const shareRecords = ref([])
const shareRecordsLoading = ref(false)
const shareLinkResult = ref({
  url: '',
  password: '',
  expireTime: ''
})

// 当前用户ID和管理员状态
const currentUserId = computed(() => userStore.userId)
const isAdmin = computed(() => userStore.isAdmin)

// 判断是否可以删除文件（所有者或管理员）
const canDelete = (row) => {
  return row.ownerId === currentUserId.value || isAdmin.value
}

// 上传地址和头部
const uploadUrl = computed(() => '/api/file/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 加载文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    let res
    if (currentFolder.value === 'public') {
      res = await getPublicFiles(queryParams)
    } else if (currentFolder.value === 'shared') {
      res = await getSharedFiles(queryParams)
    } else {
      res = await getMyFiles(queryParams)
    }
    fileList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

// 加载文件计数
const loadFileCounts = async () => {
  try {
    const [myRes, sharedRes] = await Promise.all([
      getMyFiles({ pageNum: 1, pageSize: 1 }),
      getSharedFiles({ pageNum: 1, pageSize: 1 })
    ])
    myFileCount.value = myRes.data?.total || 0
    sharedFileCount.value = sharedRes.data?.total || 0
  } catch (e) {
    console.error(e)
  }
}

// 加载用户列表
const loadUsers = async () => {
  try {
    const res = await getUserPage({ pageNum: 1, pageSize: 1000 })
    userOptions.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

// 获取文件图标
const getFileIcon = (ext) => {
  const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp']
  const videoExts = ['mp4', 'avi', 'mov', 'mkv', 'flv']
  const audioExts = ['mp3', 'wav', 'flac', 'aac']

  if (imageExts.includes(ext?.toLowerCase())) return Picture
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

// 上传
const handleUpload = () => {
  uploadDialogVisible.value = true
}

const beforeUpload = (file) => {
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过50MB')
  }
  return isLt50M
}

const submitUpload = () => {
  uploadRef.value?.submit()
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('上传成功')
    uploadDialogVisible.value = false
    loadFiles()
    loadFileCounts()
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

// 点击文件名打开详情页
const handleOpenFile = (row) => {
  router.push(`/office/file/detail/${row.id}`)
}

// 下载
const handleDownload = (row) => {
  window.open(getDownloadUrl(row.id), '_blank')
}

// 分享
const handleShare = async (row) => {
  currentFile.value = row
  shareUserId.value = null
  sharePermission.value = 1
  linkPermission.value = 1
  linkExpireDays.value = 0
  linkPassword.value = ''
  shareTab.value = 'user'
  shareDialogVisible.value = true

  // 加载分享记录
  loadShareRecords(row.id)
}

const loadShareRecords = async (fileId) => {
  shareRecordsLoading.value = true
  try {
    const res = await getShareRecords(fileId)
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
      fileId: currentFile.value.id,
      targetUserId: shareUserId.value,
      permission: sharePermission.value
    })
    ElMessage.success('分享成功')
    shareDialogVisible.value = false
    loadShareRecords(currentFile.value.id)
  } catch (e) {
    console.error(e)
  }
}

const submitCreateLink = async () => {
  try {
    const res = await createShareLink({
      fileId: currentFile.value.id,
      permission: linkPermission.value,
      expireDays: linkExpireDays.value,
      password: linkPassword.value || null
    })
    shareLinkResult.value = {
      url: `${window.location.origin}/file/share/${res.data.shareCode}`,
      password: linkPassword.value || '',
      expireTime: res.data.expireTime || '永久有效'
    }
    shareDialogVisible.value = false
    shareLinkDialogVisible.value = true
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
    loadShareRecords(currentFile.value.id)
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此文件吗？', '提示', { type: 'warning' })
    await deleteFile(row.id)
    ElMessage.success('删除成功')
    loadFiles()
    loadFileCounts()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

// 新建文件夹
const handleNewFolder = () => {
  ElMessage.info('文件夹功能开发中')
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadFiles()
}

// 监听文件夹变化
watch(currentFolder, () => {
  queryParams.pageNum = 1
  loadFiles()
})

onMounted(() => {
  loadFiles()
  loadFileCounts()
  loadUsers()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.folder-tree {
  padding: 10px 0;
}

.folder-item {
  padding: 12px 15px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 6px;
  transition: all 0.2s;
}

.folder-item:hover {
  background: #f5f7fa;
}

.folder-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.folder-badge {
  margin-left: auto;
}

.table-bar {
  margin-bottom: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.view-toggle {
  display: flex;
  align-items: center;
}

.file-name {
  display: flex;
  align-items: center;
  gap: 12px;
}

.file-name-link {
  cursor: pointer;
  transition: color 0.2s;
}

.file-name-link:hover {
  color: #409eff;
}

.file-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.file-info .name {
  font-weight: 500;
}

.file-info .meta {
  font-size: 12px;
  color: #909399;
}

/* 网格视图样式 */
.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
  padding: 10px 0;
}

.file-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px 15px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.file-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
  transform: translateY(-2px);
}

.file-icon {
  margin-bottom: 10px;
}

.file-name-grid {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 5px;
}

.file-meta-grid {
  font-size: 12px;
  color: #909399;
}
</style>
