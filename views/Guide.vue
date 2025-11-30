<template>
  <div class="page-container">
    <Sidebar />
    <div class="guide-view">
      <div class="guide-container">
        <h2 class="page-title">Safety Guidelines</h2>
        <p class="page-desc">Enhance safety awareness.</p>

        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchQuery"
            placeholder="Search..."
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <!-- 分类标签 -->
        <div class="category-tags">
          <el-tag
            v-for="category in categories"
            :key="category.value"
            :type="selectedCategory === category.value ? 'primary' : 'info'"
            class="category-tag"
            @click="selectedCategory = category.value"
          >
            {{ category.label }}
          </el-tag>
        </div>

        <!-- 指南列表 -->
        <div class="guide-list">
          <el-card
            v-for="guide in paginatedGuides"
            :key="guide.id"
            class="guide-card"
            :body-style="{ padding: '0px' }"
            @click="viewGuideDetail(guide)"
          >
            <div class="guide-card-content">
              <div class="guide-image">
                <el-image :src="guide.image" fit="cover" />
              </div>
              <div class="guide-info">
                <h3 class="guide-title">{{ guide.title }}</h3>
                <p class="guide-desc">{{ guide.description }}</p>
                <div class="guide-meta">
                  <span class="guide-category">
                    <el-tag size="small">{{ getCategoryLabel(guide.category) }}</el-tag>
                  </span>
                  <span class="guide-views">
                    <el-icon><View /></el-icon>
                    {{ guide.views }}
                  </span>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="filteredGuides.length"
            :page-sizes="[8, 16, 24, 32]"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <!-- 指南详情对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="selectedGuide?.title"
        width="60%"
        class="guide-dialog"
      >
        <div class="guide-detail" v-if="selectedGuide">
          <div class="guide-detail-header">
            <el-image :src="selectedGuide.image" fit="cover" class="detail-image" />
            <div class="detail-meta">
              <el-tag size="small">{{ getCategoryLabel(selectedGuide.category) }}</el-tag>
              <span class="detail-views">
                <el-icon><View /></el-icon>
                {{ selectedGuide.views }} 次浏览
              </span>
            </div>
          </div>
          <div class="guide-detail-content">
            <div v-for="(section, index) in selectedGuide.content" :key="index" class="content-section">
              <h4>{{ section.title }}</h4>
              <p>{{ section.text }}</p>
              <ul v-if="section.list">
                <li v-for="(item, idx) in section.list" :key="idx">{{ item }}</li>
              </ul>
            </div>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search, View } from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'

const searchQuery = ref('')
const selectedCategory = ref('all')
const currentPage = ref(1)
const pageSize = ref(8)
const dialogVisible = ref(false)
const selectedGuide = ref(null)

// 分类选项
const categories = [
  { value: 'all', label: 'All' },
  { value: 'fire', label: 'Fire safety' },
  { value: 'traffic', label: 'Traffic Safety' },
  { value: 'food', label: 'Food Safety' },
  { value: 'network', label: 'Internet Safety' },
  { value: 'emergency', label: 'Emergency Handling' },
  { value: 'theft', label: 'Theft / Loss of Property' },
  { value: 'harassment', label: 'Sexual Assault' },
  { value: 'violence', label: 'School Violence / Shooting' },
  { value: 'fraud', label: 'Fraud / Online Fraud' }
]

// 指南数据
const guides = [
  {
    id: 1,
    title: 'Campus Fire Safety Guide',
    description: 'Understand fire prevention, the use of fire extinguishers, and escape routes and other safety knowledge related to fire.',
    category: 'fire',
    image: 'https://picsum.photos/600/400?random=1',
    views: 1234,
    content: [
      {
        title: '火灾预防',
        text: '预防火灾是校园安全的重要环节，需要从日常做起。',
        list: [
          '禁止在宿舍使用大功率电器',
          '保持消防通道畅通',
          '定期检查电器设备',
          '及时清理易燃物品'
        ]
      },
      {
        title: '灭火器使用',
        text: '掌握灭火器的正确使用方法，在火灾初期及时扑救。',
        list: [
          '拔掉保险销',
          '对准火源根部',
          '按下压把',
          '左右扫射'
        ]
      },
      {
        title: '逃生路线',
        text: '熟悉校园各处的逃生路线，确保在紧急情况下能够快速撤离。'
      }
    ]
  },
  {
    id: 2,
    title: 'Campus Traffic Safety Guide',
    description: 'Learn the traffic safety rules on campus to ensure safe travel.',
    category: 'traffic',
    image: 'https://picsum.photos/600/400?random=2',
    views: 986,
    content: [
      {
        title: '校园交通规则',
        text: '遵守校园交通规则，确保交通安全。',
        list: [
          '遵守交通信号灯',
          '走人行道',
          '注意来往车辆',
          '不追逐打闹'
        ]
      },
      {
        title: '自行车安全',
        text: '正确使用自行车，确保骑行安全。'
      }
    ]
  },
  {
    id: 3,
    title: 'Food Safety Guidelines',
    description: 'Learn about food safety knowledge and prevent food poisoning.',
    category: 'food',
    image: 'https://picsum.photos/600/400?random=3',
    views: 876,
    content: [
      {
        title: '食品选购',
        text: '选择安全可靠的食品，注意查看生产日期和保质期。',
        list: [
          '选择正规商家',
          '查看食品标签',
          '注意保质期',
          '避免购买变质食品'
        ]
      }
    ]
  },
  {
    id: 4,
    title: '网络安全指南',
    description: '防范网络诈骗，保护个人信息安全',
    category: 'network',
    image: 'https://picsum.photos/600/400?random=4',
    views: 1567,
    content: [
      {
        title: '网络诈骗防范',
        text: '提高警惕，防范各类网络诈骗。',
        list: [
          '不轻信陌生链接',
          '保护个人信息',
          '警惕钓鱼网站',
          '及时举报可疑信息'
        ]
      }
    ]
  },
  {
    id: 5,
    title: '校园应急处理指南',
    description: '掌握突发事件应对方法，提高应急能力',
    category: 'emergency',
    image: 'https://picsum.photos/600/400?random=5',
    views: 765,
    content: [
      {
        title: '突发事件应对',
        text: '掌握基本的应急处理方法，确保人身安全。',
        list: [
          '保持冷静',
          '及时报警',
          '寻求帮助',
          '保护现场'
        ]
      }
    ]
  },
  {
    id: 6,
    title: '盗窃/财产丢失安全指南',
    description: '了解如何预防财产被盗，以及财产丢失后的应对方法',
    category: 'theft',
    image: 'https://picsum.photos/600/400?random=6',
    views: 932,
    content: [
      {
        title: '背景说明',
        text: '在校园里，宿舍、图书馆、健身房等场所都是高频使用的公共空间。一时疏忽，如未锁宿舍门、将背包遗忘在图书馆，可能导致财产丢失或被盗。遇到此类情况，不要惊慌，及时采取措施可以提高找回物品的概率。'
      },
      {
        title: '一、立即应对',
        list: [
          '冷静回忆最后见到物品的时间与地点（宿舍？图书馆？餐厅？）',
          '如确认被盗或遗失，立即联系宾大校园警察（24小时）：☎️ 215-573-3333，📍 地址：4040 Chestnut Street',
          '填写在线财产丢失报告（非紧急）：🔗 Property Theft Report Form',
          '联系失物招领中心 Lost & Found，☎️ 电话同上（由校园警察管理），💬 邮箱：publicsafety@publicsafety.upenn.edu'
        ]
      },
      {
        title: '二、特别建议',
        list: [
          '如丢失的是笔记本或手机，可登录 Apple ID / Google 帐户尝试定位',
          '如涉及校园卡或银行卡，请立即挂失并补办',
          '建议为贵重物品拍照记录序列号并妥善保管发票或购买记录'
        ]
      },
      {
        title: '三、其他支持',
        list: [
          '学生健康中心提供心理支持（如因财产被盗感到焦虑）',
          '学生事务处可协助协调住宿或学业问题：📍 Houston Hall 二楼，☎️ 215-898-6081'
        ]
      }
    ]
  },
  {
    id: 7,
    title: '性骚扰/性侵安全指南',
    description: '了解如何防范性骚扰/性侵，以及遭遇后的应对和寻求帮助的方法',
    category: 'harassment',
    image: 'https://picsum.photos/600/400?random=7',
    views: 1028,
    content: [
      {
        title: '背景说明',
        text: '如果你在校内或社交活动中遭遇不受欢迎的身体接触、性暗示、性暴力，或你不确定某种行为是否构成骚扰，请相信你的直觉。你并不孤单，学校有专门的资源帮助你处理这一切——你有权选择报警、就医、咨询，或只与支持者倾诉。'
      },
      {
        title: '一、紧急情况下',
        list: [
          '确保自身安全，如有危险尽快脱离现场',
          '立即拨打校警：215-573-3333',
          '如需要紧急医疗援助或证据采集：📍 Penn Presbyterian Medical Center (24/7 SANE team)，地址：51 N. 39th Street，☎️ 215-662-8000'
        ]
      },
      {
        title: '二、非紧急支持 & 报告渠道',
        list: [
          'Penn Violence Prevention (PVP)：为受害者提供咨询、协助报告、学术住宿协调等，☎️ 215-898-4481，🔗 PVP官网',
          'Title IX 性别平权办公室：如你希望通过正式渠道提起申诉，📧 titleix@upenn.edu，🔗 Title IX官网'
        ]
      },
      {
        title: '三、你有这些权利',
        list: [
          '选择是否报警、是否就医',
          '要求课程延期、宿舍更换',
          '获得免费的心理支持',
          '所有个人信息将严格保密，不影响学籍与签证'
        ]
      }
    ]
  },
  {
    id: 8,
    title: '校园暴力/枪击事件安全指南',
    description: '了解校园暴力/枪击事件的应对方法和应急处理流程',
    category: 'violence',
    image: 'https://picsum.photos/600/400?random=8',
    views: 1123,
    content: [
      {
        title: '背景说明',
        text: '美国校园偶发极端暴力事件（如持枪伤害）虽属小概率，但必须高度重视。宾大严格遵循Run-Hide-Fight的联邦应急指导方针，同时通过UPennAlert系统进行全校警报提醒，帮助师生迅速做出决策。'
      },
      {
        title: '一、发生枪击或暴力时怎么办？',
        text: '三原则：Run（逃）、Hide（藏）、Fight（反击）',
        list: [
          'Run：若能安全逃离，立即离开现场并拨打校警',
          'Hide：若无法逃脱，将门反锁、关闭灯光、躲在墙角并保持手机静音',
          'Fight：在无法逃脱、面临直接威胁时，用身边物品进行防卫'
        ]
      },
      {
        title: '二、如何获取官方通知？',
        list: [
          'UPennAlert 系统： 紧急信息会通过短信、邮件发送，🔗 注册或更新信息：https://www.publicsafety.upenn.edu/upennalert/',
          'LiveSafe App（安全 App）功能：可快速向校警汇报、定位、发送求救信号，🔗 https://www.publicsafety.upenn.edu/livesafe/'
        ]
      },
      {
        title: '三、事后支持服务',
        list: [
          '学生心理服务 CAPS：☎️ 215-898-7021',
          '学生事务处可协助后续课程安排、心理支持协调'
        ]
      }
    ]
  },
  {
    id: 9,
    title: '诈骗/网络电话诈骗安全指南',
    description: '了解常见诈骗手段，掌握防骗技巧，保护个人财产和信息安全',
    category: 'fraud',
    image: 'https://picsum.photos/600/400?random=9',
    views: 1456,
    content: [
      {
        title: '背景说明',
        text: '诈骗犯经常利用留学生对美国制度的不熟悉，以"签证异常""包裹涉案""学校停课"为名进行欺诈。宾大每年都收到数起类似报告，务必保持警惕，不要轻易泄露个人信息或进行转账操作。'
      },
      {
        title: '一、常见骗局识别',
        list: [
          '假冒FBI/IRS/中国使馆/校警电话，称你"涉嫌犯罪需转账"',
          '假冒校内邮箱发兼职邀请或中奖链接',
          '网络交易平台诈骗，如Facebook Market / 微信群卖假票',
          '邮件钓鱼：点击后自动窃取登录信息'
        ]
      },
      {
        title: '二、应对方式',
        list: [
          '立即挂断电话或忽略邮件，截图保存证据',
          '不要提供护照号、银行账户、微信转账截图等敏感信息',
          '拨打校警举报诈骗：215-573-3333',
          '如受骗金额较大，请同步联系：联邦贸易委员会（FTC）：reportfraud.ftc.gov，或宾大国际学生与学者服务处（ISSS），📍 国际大楼3701 Chestnut Street，☎️ 215-898-4661'
        ]
      },
      {
        title: '三、额外建议',
        list: [
          '建议安装Caller ID软件识别可疑电话',
          '谨慎使用VPN、微信等登录国外网站',
          '留学生可前往ISSS听讲座获取防骗培训'
        ]
      }
    ]
  }
]

// 过滤后的指南列表
const filteredGuides = computed(() => {
  let result = guides

  // 按分类过滤
  if (selectedCategory.value !== 'all') {
    result = result.filter(guide => guide.category === selectedCategory.value)
  }

  // 按搜索关键词过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(guide => 
      guide.title.toLowerCase().includes(query) ||
      guide.description.toLowerCase().includes(query)
    )
  }

  return result
})

// 分页后的指南列表
const paginatedGuides = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredGuides.value.slice(start, end)
})

// 获取分类标签
const getCategoryLabel = (category) => {
  return categories.find(c => c.value === category)?.label || category
}

// 处理分页
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

// 查看指南详情
const viewGuideDetail = (guide) => {
  selectedGuide.value = guide
  dialogVisible.value = true
}
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .guide-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .guide-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 32px;
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 24px 0 #2699fb11, 0 2px 8px 0 #3a4a6b08;

      .page-title {
        font-size: 28px;
        color: #3a4a6b;
        margin: 0 0 8px 0;
        text-align: center;
      }

      .page-desc {
        font-size: 16px;
        color: #3a4a6b99;
        text-align: center;
        margin-bottom: 40px;
      }

      .search-box {
        max-width: 600px;
        margin: 0 auto 24px;

        .search-input {
          width: 100%;
        }
      }

      .category-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
        margin-bottom: 24px;
        justify-content: center;

        .category-tag {
          cursor: pointer;
          padding: 8px 16px;
          font-size: 14px;
          border-radius: 20px;
          transition: all 0.3s;

          &:hover {
            transform: translateY(-2px);
          }
        }
      }

      .guide-list {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 24px;
        margin-bottom: 32px;

        .guide-card {
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 24px 0 #2699fb22;
          }

          .guide-card-content {
            .guide-image {
              height: 160px;
              overflow: hidden;

              .el-image {
                width: 100%;
                height: 100%;
              }
            }

            .guide-info {
              padding: 16px;

              .guide-title {
                font-size: 18px;
                color: #3a4a6b;
                margin: 0 0 8px 0;
              }

              .guide-desc {
                font-size: 14px;
                color: #3a4a6b99;
                margin: 0 0 12px 0;
                display: -webkit-box;
                -webkit-line-clamp: 2;
                -webkit-box-orient: vertical;
                overflow: hidden;
              }

              .guide-meta {
                display: flex;
                justify-content: space-between;
                align-items: center;

                .guide-views {
                  font-size: 14px;
                  color: #3a4a6b99;
                  display: flex;
                  align-items: center;
                  gap: 4px;
                }
              }
            }
          }
        }
      }

      .pagination {
        display: flex;
        justify-content: center;
        margin-top: 32px;
      }
    }
  }
}

.guide-dialog {
  :deep(.el-dialog__body) {
    padding: 24px;
  }

  .guide-detail {
    .guide-detail-header {
      margin-bottom: 24px;

      .detail-image {
        width: 100%;
        height: 240px;
        border-radius: 8px;
        margin-bottom: 16px;
      }

      .detail-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .detail-views {
          font-size: 14px;
          color: #3a4a6b99;
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }

    .guide-detail-content {
      .content-section {
        margin-bottom: 24px;

        h4 {
          font-size: 18px;
          color: #3a4a6b;
          margin: 0 0 12px 0;
        }

        p {
          font-size: 14px;
          color: #3a4a6b;
          line-height: 1.6;
          margin: 0 0 12px 0;
        }

        ul {
          margin: 0;
          padding-left: 20px;

          li {
            font-size: 14px;
            color: #3a4a6b;
            line-height: 1.6;
            margin-bottom: 8px;
          }
        }
      }
    }
  }
}
</style> 