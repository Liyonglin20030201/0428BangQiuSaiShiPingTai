<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon team-icon">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.teamCount }}</div>
              <div class="stat-label">球队数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon game-icon">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.gameCount }}</div>
              <div class="stat-label">比赛场次</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon season-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.seasonCount }}</div>
              <div class="stat-label">赛季数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>近期比赛</span>
          </template>
          <el-table :data="recentGames" style="width: 100%">
            <el-table-column prop="homeTeam" label="主队" width="120" />
            <el-table-column label="比分" width="100" align="center">
              <template #default="{ row }">
                <span class="score">
                  {{ row.homeScore }} : {{ row.awayScore }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="awayTeam" label="客队" width="120" />
            <el-table-column prop="gameDate" label="比赛日期" width="120" />
            <el-table-column prop="gameTime" label="时间" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>赛事通知</span>
          </template>
          <div class="notice-list">
            <div v-for="notice in notices" :key="notice.id" class="notice-item">
              <div class="notice-title" :class="{ 'is-top': notice.isTop }">
                <el-tag v-if="notice.isTop" type="danger" size="small" effect="plain">置顶</el-tag>
                {{ notice.title }}
              </div>
              <div class="notice-time">{{ notice.publishTime }}</div>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无通知" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

const stats = reactive({
  userCount: 0,
  teamCount: 0,
  gameCount: 0,
  seasonCount: 0
})

const recentGames = ref([
  {
    homeTeam: '北京猛虎队',
    homeScore: 5,
    awayTeam: '上海金鹰队',
    awayScore: 3,
    gameDate: '2024-04-28',
    gameTime: '14:00',
    status: 2
  },
  {
    homeTeam: '广东猎豹队',
    homeScore: 4,
    awayTeam: '江苏钜马队',
    awayScore: 6,
    gameDate: '2024-04-28',
    gameTime: '16:00',
    status: 1
  },
  {
    homeTeam: '四川蛟龙队',
    homeScore: 0,
    awayTeam: '天津雄狮队',
    awayScore: 0,
    gameDate: '2024-04-29',
    gameTime: '10:00',
    status: 0
  }
])

const notices = ref([
  {
    id: 1,
    title: '2024赛季常规赛即将开始',
    isTop: 1,
    publishTime: '2024-04-25 10:00'
  },
  {
    id: 2,
    title: '关于比赛场地调整的通知',
    isTop: 0,
    publishTime: '2024-04-24 15:30'
  }
])

function getStatusType(status) {
  const typeMap = {
    0: '',
    1: 'primary',
    2: 'success'
  }
  return typeMap[status] || ''
}

function getStatusText(status) {
  const textMap = {
    0: '未开始',
    1: '进行中',
    2: '已结束'
  }
  return textMap[status] || '未知'
}

onMounted(() => {
  stats.userCount = 128
  stats.teamCount = 16
  stats.gameCount = 256
  stats.seasonCount = 5
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    .stat-item {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        color: #fff;
        
        &.user-icon {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        &.team-icon {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
        &.game-icon {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        }
        &.season-icon {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
        }
      }
      
      .stat-info {
        margin-left: 20px;
        
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
  
  .score {
    font-size: 18px;
    font-weight: 600;
    color: #409EFF;
  }
  
  .notice-list {
    .notice-item {
      padding: 12px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .notice-title {
        font-size: 14px;
        color: #303133;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        
        &.is-top {
          .el-tag {
            margin-right: 8px;
          }
        }
      }
      
      .notice-time {
        font-size: 12px;
        color: #909399;
        margin-top: 6px;
      }
    }
  }
}
</style>
