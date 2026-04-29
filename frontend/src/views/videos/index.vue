<template>
  <div class="videos-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="filterForm.keyword" placeholder="搜索视频标题" clearable />
        </el-form-item>
        <el-form-item label="视频类型">
          <el-select v-model="filterForm.videoType" placeholder="请选择类型" clearable>
            <el-option label="完整比赛" :value="0" />
            <el-option label="精彩集锦" :value="1" />
            <el-option label="关键判罚" :value="2" />
            <el-option label="战术分析" :value="3" />
            <el-option label="球员特写" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="赛季">
          <el-select v-model="filterForm.seasonId" placeholder="请选择赛季" clearable>
            <el-option v-for="season in seasons" :key="season.id" :label="season.seasonName" :value="season.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-tabs v-model="activeTab" class="videos-tabs">
      <el-tab-pane label="视频列表" name="list">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>视频管理</span>
              <el-button type="primary" @click="showUploadDialog">
                <el-icon><Upload /></el-icon> 上传视频
              </el-button>
            </div>
          </template>
          
          <div class="video-grid">
            <div v-for="video in videoList" :key="video.id" class="video-card" @click="viewVideo(video)">
              <div class="video-thumbnail">
                <img :src="video.thumbnailUrl || 'https://picsum.photos/400/225'" alt="缩略图" />
                <div class="video-overlay">
                  <el-icon class="play-icon"><VideoPlay /></el-icon>
                </div>
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
                <div v-if="video.isFeatured" class="featured-badge">
                  <el-tag type="danger" size="small" effect="dark">精选</el-tag>
                </div>
              </div>
              <div class="video-info">
                <div class="video-title" :title="video.videoTitle">{{ video.videoTitle }}</div>
                <div class="video-meta">
                  <span class="meta-item">
                    <el-icon><View /></el-icon> {{ video.viewCount }}
                  </span>
                  <span class="meta-item">
                    <el-icon><ChatDotRound /></el-icon> {{ video.commentCount }}
                  </span>
                  <span class="meta-item">
                    <el-icon><GoodFilled /></el-icon> {{ video.likeCount }}
                  </span>
                </div>
                <div class="video-footer">
                  <el-tag :type="getVideoTypeTagType(video.videoType)" size="small">
                    {{ getVideoTypeName(video.videoType) }}
                  </el-tag>
                  <span class="upload-time">{{ video.uploadTime }}</span>
                </div>
              </div>
              <div class="video-actions">
                <el-dropdown trigger="click">
                  <el-button type="primary" link>
                    操作 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click.stop="viewVideo(video)">
                        <el-icon><View /></el-icon> 播放
                      </el-dropdown-item>
                      <el-dropdown-item @click.stop="editVideo(video)">
                        <el-icon><Edit /></el-icon> 编辑
                      </el-dropdown-item>
                      <el-dropdown-item @click.stop="toggleFeatured(video)">
                        <el-icon><Star /></el-icon> {{ video.isFeatured ? '取消精选' : '设为精选' }}
                      </el-dropdown-item>
                      <el-dropdown-item @click.stop="video.status === 1 ? unpublishVideo(video) : publishVideo(video)">
                        <el-icon><UploadFilled /></el-icon> {{ video.status === 1 ? '下架' : '发布' }}
                      </el-dropdown-item>
                      <el-dropdown-item divided @click.stop="deleteVideo(video)" style="color: #F56C6C">
                        <el-icon><Delete /></el-icon> 删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </div>

          <el-empty v-if="videoList.length === 0" description="暂无视频" />

          <el-pagination
            v-model:current-page="pagination.current"
            :page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[12, 24, 48]"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px; justify-content: flex-end"
            @size-change="loadVideoList"
            @current-change="loadVideoList"
          />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="精彩集锦" name="highlights">
        <el-card>
          <template #header>
            <span>精彩集锦</span>
          </template>
          <div class="video-grid">
            <div v-for="video in highlightsList" :key="video.id" class="video-card" @click="viewVideo(video)">
              <div class="video-thumbnail">
                <img :src="video.thumbnailUrl || 'https://picsum.photos/400/225?random=' + video.id" alt="缩略图" />
                <div class="video-overlay">
                  <el-icon class="play-icon"><VideoPlay /></el-icon>
                </div>
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              </div>
              <div class="video-info">
                <div class="video-title">{{ video.videoTitle }}</div>
                <div class="video-meta">
                  <span class="meta-item"><el-icon><View /></el-icon> {{ video.viewCount }}</span>
                  <span class="meta-item"><el-icon><GoodFilled /></el-icon> {{ video.likeCount }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="关键判罚" name="calls">
        <el-card>
          <template #header>
            <span>关键判罚回放</span>
          </template>
          <div class="video-grid">
            <div v-for="video in callsList" :key="video.id" class="video-card" @click="viewVideo(video)">
              <div class="video-thumbnail">
                <img :src="video.thumbnailUrl || 'https://picsum.photos/400/225?random=' + (video.id + 100)'" alt="缩略图" />
                <div class="video-overlay">
                  <el-icon class="play-icon"><VideoPlay /></el-icon>
                </div>
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              </div>
              <div class="video-info">
                <div class="video-title">{{ video.videoTitle }}</div>
                <div class="video-meta">
                  <span class="meta-item"><el-icon><View /></el-icon> {{ video.viewCount }}</span>
                  <span class="meta-item"><el-icon><ChatDotRound /></el-icon> {{ video.commentCount }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="战术分析" name="tactical">
        <el-card>
          <template #header>
            <span>战术分析视频</span>
          </template>
          <div class="video-grid">
            <div v-for="video in tacticalList" :key="video.id" class="video-card" @click="viewVideo(video)">
              <div class="video-thumbnail">
                <img :src="video.thumbnailUrl || 'https://picsum.photos/400/225?random=' + (video.id + 200)'" alt="缩略图" />
                <div class="video-overlay">
                  <el-icon class="play-icon"><VideoPlay /></el-icon>
                </div>
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              </div>
              <div class="video-info">
                <div class="video-title">{{ video.videoTitle }}</div>
                <div class="video-meta">
                  <span class="meta-item"><el-icon><View /></el-icon> {{ video.viewCount }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="uploadDialogVisible" :title="isEdit ? '编辑视频' : '上传视频'" width="700px">
      <el-form :model="videoForm" label-width="100px">
        <el-form-item label="视频标题" required>
          <el-input v-model="videoForm.videoTitle" placeholder="请输入视频标题" />
        </el-form-item>
        <el-form-item label="视频描述">
          <el-input v-model="videoForm.videoDescription" type="textarea" :rows="3" placeholder="请输入视频描述" />
        </el-form-item>
        <el-form-item label="视频类型" required>
          <el-select v-model="videoForm.videoType" placeholder="请选择视频类型" style="width: 100%">
            <el-option label="完整比赛" :value="0" />
            <el-option label="精彩集锦" :value="1" />
            <el-option label="关键判罚" :value="2" />
            <el-option label="战术分析" :value="3" />
            <el-option label="球员特写" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联赛程">
          <el-select v-model="videoForm.scheduleId" placeholder="关联比赛（可选）" style="width: 100%" clearable>
            <el-option v-for="game in games" :key="game.id" :label="game.gameName" :value="game.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="赛季">
          <el-select v-model="videoForm.seasonId" placeholder="选择赛季" style="width: 100%">
            <el-option v-for="season in seasons" :key="season.id" :label="season.seasonName" :value="season.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="视频文件">
          <el-upload
            class="video-uploader"
            drag
            action="#"
            :auto-upload="false"
            accept="video/*"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将视频文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 MP4、MOV、AVI 格式，文件大小不超过 500MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="缩略图">
          <el-upload
            class="avatar-uploader"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            accept="image/*"
          >
            <img v-if="videoForm.thumbnailUrl" :src="videoForm.thumbnailUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="videoForm.tags" multiple filterable allow-create placeholder="选择或输入标签" style="width: 100%">
            <el-option label="本垒打" value="本垒打" />
            <el-option label="三振" value="三振" />
            <el-option label="盗垒" value="盗垒" />
            <el-option label="精彩扑救" value="精彩扑救" />
            <el-option label="关键安打" value="关键安打" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveVideo">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="playerDialogVisible" title="视频播放" width="900px" :before-close="handleClosePlayer">
      <div class="video-player">
        <div class="player-container">
          <div class="player-placeholder">
            <el-icon class="player-icon"><VideoPlay /></el-icon>
            <div class="player-title">{{ currentVideo?.videoTitle }}</div>
            <div class="player-duration">时长: {{ formatDuration(currentVideo?.duration) }}</div>
            <div class="player-hint">视频播放区域（可集成Video.js或其他播放器）</div>
          </div>
          <div class="player-controls">
            <div class="progress-bar">
              <div class="progress-bar-fill" style="width: 35%"></div>
            </div>
            <div class="controls-row">
              <div class="controls-left">
                <el-button type="primary" link><el-icon><VideoPlay /></el-icon></el-button>
                <el-button type="primary" link><el-icon><DArrowLeft /></el-icon></el-button>
                <el-button type="primary" link><el-icon><DArrowRight /></el-icon></el-button>
                <span class="time-text">03:24 / {{ formatDuration(currentVideo?.duration) }}</span>
              </div>
              <div class="controls-right">
                <el-button type="primary" link><el-icon><Volume /></el-icon></el-button>
                <el-select v-model="playbackRate" placeholder="倍速" style="width: 80px">
                  <el-option label="0.5x" :value="0.5" />
                  <el-option label="1x" :value="1" />
                  <el-option label="1.5x" :value="1.5" />
                  <el-option label="2x" :value="2" />
                </el-select>
                <el-button type="primary" link><el-icon><FullScreen /></el-icon></el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="video-angles">
          <div class="angles-header">多角度回放</div>
          <div class="angles-list">
            <div 
              v-for="(clip, index) in videoClips" 
              :key="clip.id"
              class="angle-item"
              :class="{ active: activeClipIndex === index }"
              @click="selectClip(index)"
            >
              <img :src="clip.thumbnailUrl || 'https://picsum.photos/120/80?random=' + clip.id'" class="angle-thumbnail" />
              <div class="angle-info">
                <div class="angle-title">{{ clip.clipTitle || clip.angleType || `片段${index + 1}` }}</div>
                <div class="angle-time">{{ formatDuration(clip.duration) }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="video-detail-tabs">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="详情" name="info">
            <div class="detail-info">
              <h3>{{ currentVideo?.videoTitle }}</h3>
              <div class="detail-meta">
                <span class="meta-item">
                  <el-icon><View /></el-icon> {{ currentVideo?.viewCount }} 次观看
                </span>
                <span class="meta-item">
                  上传于 {{ currentVideo?.uploadTime }}
                </span>
              </div>
              <div class="detail-desc">{{ currentVideo?.videoDescription }}</div>
              <div class="detail-tags">
                <el-tag v-for="tag in currentVideoTags" :key="tag" size="small">{{ tag }}</el-tag>
              </div>
              <div class="detail-actions">
                <el-button :type="isLiked ? 'danger' : 'default'" @click="toggleLike">
                  <el-icon><GoodFilled /></el-icon> 点赞 ({{ currentVideo?.likeCount }})
                </el-button>
                <el-button>
                  <el-icon><Share /></el-icon> 分享
                </el-button>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="评论" name="comments">
            <div class="comments-section">
              <el-input
                v-model="newComment"
                type="textarea"
                :rows="3"
                placeholder="发表评论..."
              />
              <el-button type="primary" style="margin-top: 10px" @click="submitComment">发表评论</el-button>

              <div class="comments-list">
                <div v-for="comment in comments" :key="comment.id" class="comment-item">
                  <div class="comment-header">
                    <el-avatar :size="36">{{ comment.userName?.charAt(0) }}</el-avatar>
                    <div class="comment-user">
                      <div class="comment-username">{{ comment.userName }}</div>
                      <div class="comment-time">{{ comment.createTime }}</div>
                    </div>
                  </div>
                  <div class="comment-content">{{ comment.content }}</div>
                  <div class="comment-actions">
                    <el-button type="primary" link size="small">
                      <el-icon><Good /></el-icon> {{ comment.likeCount }}
                    </el-button>
                    <el-button type="primary" link size="small">回复</el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="战术标记" name="markers">
            <div class="markers-section">
              <div class="markers-toolbar">
                <el-button type="primary" size="small" @click="showAddMarkerDialog">
                  <el-icon><Plus /></el-icon> 添加标记
                </el-button>
                <el-switch v-model="showPublicMarkers" active-text="显示公开标记" inactive-text="仅显示我的" />
              </div>

              <div class="markers-timeline">
                <div class="timeline-bar">
                  <div class="timeline-track"></div>
                  <div 
                    v-for="(marker, index) in markers" 
                    :key="marker.id"
                    class="timeline-marker"
                    :style="{ left: (marker.timestampStart / (currentVideo?.duration || 100)) * 100 + '%' }"
                    @click="selectMarker(index)"
                  >
                    <el-tooltip :content="marker.markerName" placement="top">
                      <div class="marker-dot" :class="{ active: activeMarkerIndex === index }"></div>
                    </el-tooltip>
                  </div>
                </div>
              </div>

              <div class="markers-list">
                <div 
                  v-for="(marker, index) in markers" 
                  :key="marker.id"
                  class="marker-item"
                  :class="{ active: activeMarkerIndex === index }"
                  @click="selectMarker(index)"
                >
                  <div class="marker-time">{{ formatTime(marker.timestampStart) }} - {{ formatTime(marker.timestampEnd) }}</div>
                  <div class="marker-name">{{ marker.markerName }}</div>
                  <div class="marker-type">
                    <el-tag size="small">{{ marker.markerType }}</el-tag>
                  </div>
                  <div class="marker-notes">{{ marker.notes }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>

    <el-dialog v-model="markerDialogVisible" title="添加战术标记" width="500px">
      <el-form :model="markerForm" label-width="100px">
        <el-form-item label="标记名称" required>
          <el-input v-model="markerForm.markerName" placeholder="请输入标记名称" />
        </el-form-item>
        <el-form-item label="标记类型">
          <el-select v-model="markerForm.markerType" placeholder="请选择类型" style="width: 100%">
            <el-option label="进攻战术" value="进攻战术" />
            <el-option label="防守战术" value="防守战术" />
            <el-option label="投球策略" value="投球策略" />
            <el-option label="跑垒分析" value="跑垒分析" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间(秒)">
          <el-input-number v-model="markerForm.timestampStart" :min="0" :max="currentVideo?.duration || 9999" />
        </el-form-item>
        <el-form-item label="结束时间(秒)">
          <el-input-number v-model="markerForm.timestampEnd" :min="0" :max="currentVideo?.duration || 9999" />
        </el-form-item>
        <el-form-item label="分析笔记">
          <el-input v-model="markerForm.notes" type="textarea" :rows="3" placeholder="请输入战术分析笔记" />
        </el-form-item>
        <el-form-item label="公开">
          <el-switch v-model="markerForm.isPublic" active-text="是" inactive-text="否" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="markerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMarker">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Upload, VideoPlay, View, ChatDotRound, GoodFilled, 
  ArrowDown, Edit, Star, UploadFilled, Delete, Plus,
  Share, Volume, FullScreen, DArrowLeft, DArrowRight, Good
} from '@element-plus/icons-vue'

const activeTab = ref('list')
const uploadDialogVisible = ref(false)
const playerDialogVisible = ref(false)
const markerDialogVisible = ref(false)
const isEdit = ref(false)
const detailTab = ref('info')

const filterForm = reactive({
  keyword: '',
  videoType: null,
  seasonId: null,
  status: null
})

const seasons = ref([])
const games = ref([])
const videoList = ref([])
const highlightsList = ref([])
const callsList = ref([])
const tacticalList = ref([])

const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

const videoForm = reactive({
  id: null,
  videoTitle: '',
  videoDescription: '',
  videoType: 0,
  scheduleId: null,
  seasonId: null,
  thumbnailUrl: '',
  tags: []
})

const currentVideo = ref(null)
const videoClips = ref([])
const activeClipIndex = ref(0)
const playbackRate = ref(1)
const isLiked = ref(false)
const newComment = ref('')
const comments = ref([])
const markers = ref([])
const showPublicMarkers = ref(true)
const activeMarkerIndex = ref(-1)

const markerForm = reactive({
  markerName: '',
  markerType: '',
  timestampStart: 0,
  timestampEnd: 0,
  notes: '',
  isPublic: 0
})

const currentVideoTags = computed(() => {
  if (currentVideo.value?.tags) {
    return currentVideo.value.tags.split(',')
  }
  return []
})

const mockVideoList = [
  { id: 1, videoTitle: '2024赛季常规赛 北京猛虎队 vs 上海金鹰队 全场录像', videoDescription: '2024年4月28日北京猛虎队主场迎战上海金鹰队的完整比赛录像', videoType: 0, thumbnailUrl: '', duration: 10800, viewCount: 1256, likeCount: 89, commentCount: 23, uploadTime: '2024-04-28 18:30', status: 1, isFeatured: 1, tags: '完整比赛,2024赛季,北京猛虎队' },
  { id: 2, videoTitle: '精彩集锦：本周十佳本垒打', videoDescription: '本周比赛中最精彩的十个本垒打集锦', videoType: 1, thumbnailUrl: '', duration: 480, viewCount: 3567, likeCount: 256, commentCount: 45, uploadTime: '2024-04-27 10:00', status: 1, isFeatured: 1, tags: '本垒打,精彩集锦' },
  { id: 3, videoTitle: '关键判罚：第5局争议球回放', videoDescription: '北京猛虎队vs上海金鹰队第5局的争议判罚多角度回放', videoType: 2, thumbnailUrl: '', duration: 120, viewCount: 2345, likeCount: 123, commentCount: 67, uploadTime: '2024-04-28 20:00', status: 1, isFeatured: 0, tags: '争议判罚,关键回合' },
  { id: 4, videoTitle: '战术分析：如何破解内野防守布阵', videoDescription: '教练团队分析如何应对对手的内野防守战术', videoType: 3, thumbnailUrl: '', duration: 600, viewCount: 567, likeCount: 45, commentCount: 8, uploadTime: '2024-04-26 14:00', status: 1, isFeatured: 0, tags: '战术分析,内野防守' },
  { id: 5, videoTitle: '球员特写：张三赛季精彩表现', videoDescription: '北京猛虎队王牌投手张三本赛季的精彩表现集锦', videoType: 4, thumbnailUrl: '', duration: 300, viewCount: 1890, likeCount: 178, commentCount: 34, uploadTime: '2024-04-25 16:00', status: 1, isFeatured: 0, tags: '球员特写,张三' }
]

const mockComments = [
  { id: 1, userName: '球迷小王', content: '这场比赛太精彩了！', createTime: '2024-04-28 20:30', likeCount: 12 },
  { id: 2, userName: '棒球爱好者', content: '第5局那个判罚确实有争议，回放角度很清楚', createTime: '2024-04-28 21:00', likeCount: 8 },
  { id: 3, userName: '教练小李', content: '这个战术分析视频很有价值，学习了', createTime: '2024-04-27 15:30', likeCount: 15 }
]

const mockMarkers = [
  { id: 1, markerName: '第一局先发投手分析', markerType: '投球策略', timestampStart: 120, timestampEnd: 180, notes: '观察先发投手的球路变化和速度控制', isPublic: 1 },
  { id: 2, markerName: '第三局跑垒战术', markerType: '跑垒分析', timestampStart: 600, timestampEnd: 660, notes: '一垒跑者如何利用投手投球节奏盗垒', isPublic: 1 },
  { id: 3, markerName: '第七局防守布阵', markerType: '防守战术', timestampStart: 1500, timestampEnd: 1560, notes: '比分接近时的内野站位调整', isPublic: 0 }
]

const mockClips = [
  { id: 1, clipTitle: '主视角', angleType: '主视角', duration: 120, thumbnailUrl: '' },
  { id: 2, clipTitle: '慢动作回放', angleType: '慢动作', duration: 30, thumbnailUrl: '' },
  { id: 3, clipTitle: '俯视角度', angleType: '俯视', duration: 120, thumbnailUrl: '' }
]

function formatDuration(seconds) {
  if (!seconds) return '00:00'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  if (h > 0) {
    return `${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
  }
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function formatTime(seconds) {
  if (!seconds) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function getVideoTypeTagType(type) {
  const types = { 0: 'primary', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
  return types[type] || 'info'
}

function getVideoTypeName(type) {
  const names = { 0: '完整比赛', 1: '精彩集锦', 2: '关键判罚', 3: '战术分析', 4: '球员特写' }
  return names[type] || '未知'
}

function handleSearch() {
  ElMessage.success('查询条件已应用')
}

function handleReset() {
  filterForm.keyword = ''
  filterForm.videoType = null
  filterForm.seasonId = null
  filterForm.status = null
}

function loadVideoList() {
  videoList.value = mockVideoList
  pagination.total = mockVideoList.length
}

function showUploadDialog() {
  isEdit.value = false
  videoForm.id = null
  videoForm.videoTitle = ''
  videoForm.videoDescription = ''
  videoForm.videoType = 0
  videoForm.scheduleId = null
  videoForm.seasonId = null
  videoForm.thumbnailUrl = ''
  videoForm.tags = []
  uploadDialogVisible.value = true
}

function viewVideo(video) {
  currentVideo.value = video
  videoClips.value = mockClips
  comments.value = mockComments
  markers.value = mockMarkers
  activeClipIndex.value = 0
  activeMarkerIndex.value = -1
  isLiked.value = false
  detailTab.value = 'info'
  playerDialogVisible.value = true
}

function editVideo(video) {
  isEdit.value = true
  videoForm.id = video.id
  videoForm.videoTitle = video.videoTitle
  videoForm.videoDescription = video.videoDescription
  videoForm.videoType = video.videoType
  videoForm.thumbnailUrl = video.thumbnailUrl
  videoForm.tags = video.tags?.split(',') || []
  uploadDialogVisible.value = true
}

function toggleFeatured(video) {
  video.isFeatured = !video.isFeatured
  ElMessage.success(video.isFeatured ? '已设为精选' : '已取消精选')
}

function publishVideo(video) {
  video.status = 1
  ElMessage.success('视频已发布')
}

function unpublishVideo(video) {
  ElMessageBox.confirm('确定要下架该视频吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    video.status = 2
    ElMessage.success('视频已下架')
  }).catch(() => {})
}

function deleteVideo(video) {
  ElMessageBox.confirm('确定要删除该视频吗？此操作不可恢复。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    videoList.value = videoList.value.filter(v => v.id !== video.id)
    ElMessage.success('视频已删除')
  }).catch(() => {})
}

function handleSaveVideo() {
  if (!videoForm.videoTitle) {
    ElMessage.warning('请输入视频标题')
    return
  }
  ElMessage.success(isEdit.value ? '视频已更新' : '视频上传成功')
  uploadDialogVisible.value = false
}

function handleClosePlayer() {
  playerDialogVisible.value = false
}

function selectClip(index) {
  activeClipIndex.value = index
  ElMessage.info(`切换到片段: ${videoClips.value[index].clipTitle || videoClips.value[index].angleType}`)
}

function toggleLike() {
  isLiked.value = !isLiked.value
  if (isLiked.value) {
    currentVideo.value.likeCount++
    ElMessage.success('点赞成功')
  } else {
    currentVideo.value.likeCount--
    ElMessage.info('已取消点赞')
  }
}

function submitComment() {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  comments.value.unshift({
    id: Date.now(),
    userName: '当前用户',
    content: newComment.value,
    createTime: '刚刚',
    likeCount: 0
  })
  newComment.value = ''
  ElMessage.success('评论发表成功')
}

function selectMarker(index) {
  activeMarkerIndex.value = index
  ElMessage.info(`选中标记: ${markers.value[index].markerName}`)
}

function showAddMarkerDialog() {
  markerForm.markerName = ''
  markerForm.markerType = ''
  markerForm.timestampStart = 0
  markerForm.timestampEnd = 60
  markerForm.notes = ''
  markerForm.isPublic = 0
  markerDialogVisible.value = true
}

function handleSaveMarker() {
  if (!markerForm.markerName) {
    ElMessage.warning('请输入标记名称')
    return
  }
  markers.value.push({
    id: Date.now(),
    ...markerForm
  })
  ElMessage.success('战术标记已添加')
  markerDialogVisible.value = false
}

onMounted(() => {
  seasons.value = [
    { id: 1, seasonName: '2024赛季' },
    { id: 2, seasonName: '2023赛季' }
  ]
  games.value = [
    { id: 1, gameName: '北京猛虎队 vs 上海金鹰队' },
    { id: 2, gameName: '广东猎豹队 vs 天津雄狮队' }
  ]
  videoList.value = mockVideoList
  highlightsList.value = mockVideoList.filter(v => v.videoType === 1)
  callsList.value = mockVideoList.filter(v => v.videoType === 2)
  tacticalList.value = mockVideoList.filter(v => v.videoType === 3)
  pagination.total = mockVideoList.length
})
</script>

<style lang="scss" scoped>
.videos-container {
  .filter-card {
    margin-bottom: 20px;
  }

  .filter-form {
    display: flex;
    flex-wrap: wrap;
  }

  .videos-tabs {
    .el-tabs__header {
      margin-bottom: 20px;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .video-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
  }

  .video-card {
    cursor: pointer;
    border-radius: 8px;
    overflow: hidden;
    background: #fff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
    }

    .video-thumbnail {
      position: relative;
      height: 160px;
      overflow: hidden;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .video-overlay {
        position: absolute;
        inset: 0;
        background: rgba(0, 0, 0, 0.3);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s ease;

        .play-icon {
          font-size: 48px;
          color: #fff;
        }
      }

      &:hover .video-overlay {
        opacity: 1;
      }

      .video-duration {
        position: absolute;
        bottom: 8px;
        right: 8px;
        background: rgba(0, 0, 0, 0.7);
        color: #fff;
        padding: 2px 6px;
        border-radius: 4px;
        font-size: 12px;
      }

      .featured-badge {
        position: absolute;
        top: 8px;
        left: 8px;
      }
    }

    .video-info {
      padding: 12px;

      .video-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        margin-bottom: 8px;
      }

      .video-meta {
        display: flex;
        gap: 15px;
        font-size: 12px;
        color: #909399;
        margin-bottom: 10px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .video-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .upload-time {
          font-size: 12px;
          color: #c0c4cc;
        }
      }
    }

    .video-actions {
      padding: 0 12px 12px;
      border-top: 1px solid #ebeef5;
      margin-top: 12px;
      padding-top: 12px;
      display: flex;
      justify-content: flex-end;
    }
  }

  .video-player {
    .player-container {
      background: #000;
      border-radius: 8px;
      overflow: hidden;

      .player-placeholder {
        position: relative;
        height: 450px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);

        .player-icon {
          font-size: 80px;
          color: #409EFF;
          margin-bottom: 20px;
        }

        .player-title {
          font-size: 18px;
          color: #fff;
          margin-bottom: 10px;
        }

        .player-duration {
          font-size: 14px;
          color: #909399;
          margin-bottom: 20px;
        }

        .player-hint {
          font-size: 12px;
          color: #606266;
        }
      }

      .player-controls {
        background: rgba(0, 0, 0, 0.8);
        padding: 10px 20px;

        .progress-bar {
          height: 4px;
          background: #404040;
          border-radius: 2px;
          margin-bottom: 10px;
          cursor: pointer;

          .progress-bar-fill {
            height: 100%;
            background: #409EFF;
            border-radius: 2px;
          }
        }

        .controls-row {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .controls-left,
          .controls-right {
            display: flex;
            align-items: center;
            gap: 10px;
          }

          .time-text {
            color: #fff;
            font-size: 12px;
          }
        }
      }
    }

    .video-angles {
      margin-top: 20px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;

      .angles-header {
        font-weight: 600;
        margin-bottom: 10px;
        color: #303133;
      }

      .angles-list {
        display: flex;
        gap: 10px;
        overflow-x: auto;
        padding-bottom: 10px;
      }

      .angle-item {
        flex-shrink: 0;
        cursor: pointer;
        border: 2px solid transparent;
        border-radius: 8px;
        overflow: hidden;
        transition: all 0.3s ease;

        &.active {
          border-color: #409EFF;
          box-shadow: 0 0 10px rgba(64, 158, 255, 0.3);
        }

        .angle-thumbnail {
          width: 120px;
          height: 68px;
          object-fit: cover;
        }

        .angle-info {
          padding: 6px;
          background: #fff;

          .angle-title {
            font-size: 12px;
            font-weight: 500;
            margin-bottom: 2px;
          }

          .angle-time {
            font-size: 11px;
            color: #909399;
          }
        }
      }
    }
  }

  .video-detail-tabs {
    margin-top: 20px;

    .detail-info {
      h3 {
        margin-bottom: 15px;
        color: #303133;
      }

      .detail-meta {
        display: flex;
        gap: 20px;
        margin-bottom: 15px;
        font-size: 14px;
        color: #909399;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .detail-desc {
        margin-bottom: 15px;
        line-height: 1.6;
        color: #606266;
      }

      .detail-tags {
        margin-bottom: 15px;

        .el-tag {
          margin-right: 8px;
        }
      }

      .detail-actions {
        display: flex;
        gap: 10px;
      }
    }

    .comments-section {
      .comments-list {
        margin-top: 20px;

        .comment-item {
          padding: 15px 0;
          border-bottom: 1px solid #ebeef5;

          &:last-child {
            border-bottom: none;
          }

          .comment-header {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 8px;

            .comment-user {
              .comment-username {
                font-weight: 500;
                color: #303133;
              }

              .comment-time {
                font-size: 12px;
                color: #909399;
              }
            }
          }

          .comment-content {
            line-height: 1.6;
            color: #606266;
            margin-bottom: 8px;
          }

          .comment-actions {
            display: flex;
            gap: 10px;
          }
        }
      }
    }

    .markers-section {
      .markers-toolbar {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
      }

      .markers-timeline {
        margin-bottom: 20px;

        .timeline-bar {
          position: relative;
          height: 40px;
          background: #f5f7fa;
          border-radius: 4px;
          padding: 0 10px;
          display: flex;
          align-items: center;

          .timeline-track {
            width: 100%;
            height: 4px;
            background: #e4e7ed;
            border-radius: 2px;
          }

          .timeline-marker {
            position: absolute;
            top: 50%;
            transform: translate(-50%, -50%);

            .marker-dot {
              width: 12px;
              height: 12px;
              border-radius: 50%;
              background: #909399;
              cursor: pointer;
              transition: all 0.3s ease;

              &.active {
                width: 16px;
                height: 16px;
                background: #409EFF;
                box-shadow: 0 0 8px rgba(64, 158, 255, 0.5);
              }

              &:hover {
                transform: scale(1.2);
              }
            }
          }
        }
      }

      .markers-list {
        .marker-item {
          padding: 12px;
          background: #f5f7fa;
          border-radius: 8px;
          margin-bottom: 10px;
          cursor: pointer;
          transition: all 0.3s ease;
          border: 2px solid transparent;

          &.active {
            border-color: #409EFF;
            background: #ecf5ff;
          }

          .marker-time {
            font-size: 12px;
            color: #409EFF;
            font-weight: 500;
            margin-bottom: 4px;
          }

          .marker-name {
            font-weight: 500;
            color: #303133;
            margin-bottom: 4px;
          }

          .marker-type {
            margin-bottom: 4px;
          }

          .marker-notes {
            font-size: 13px;
            color: #606266;
          }
        }
      }
    }
  }

  .video-uploader {
    :deep(.el-upload-dragger) {
      width: 100%;
    }
  }

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);

      &:hover {
        border-color: var(--el-color-primary);
      }
    }

    .avatar-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 120px;
      height: 80px;
      line-height: 80px;
      text-align: center;
    }

    .avatar {
      width: 120px;
      height: 80px;
      display: block;
      object-fit: cover;
    }
  }
}
</style>
