<template>
  <div class="page-container">
    <Sidebar />
    <div class="social-media-view">
      <div class="social-media-container">
        <h2 class="page-title">Follow us on social media!</h2>
        <p class="page-desc">Obtain safety alerts and safety knowledge.</p>
        
        <div class="social-grid">
          <a href="https://www.publicsafety.upenn.edu/" target="_blank" class="social-card weibo">
            <div class="card-content">
              <el-icon class="platform-icon"><Platform /></el-icon>
              <div class="platform-info">
                <h3>Penn Safety</h3>
                <p>@Official Website</p>
              </div>
              <div class="follower-count">
                <span class="count">NEW</span>
                <span class="label">Click here!</span>
              </div>
            </div>
            <div class="card-footer">
              <span class="latest-post">Connection & Engagement</span>
            </div>
          </a>

          <a href="https://www.publicsafety.upenn.edu/safety-initiatives/pennguardian/" target="_blank" class="social-card wechat">
            <div class="card-content">
              <el-icon class="platform-icon"><ChatDotRound /></el-icon>
              <div class="platform-info">
                <h3>Penn Guardian </h3>
                <p>APP</p>
              </div>
              <div class="follower-count">
                <span class="count">HOT！</span>
                <span class="label">Download</span>
              </div>
            </div>
            <div class="card-footer">
              <span class="latest-post">Share  info with the public security department.</span>
            </div>
          </a>

          <a href="https://www.facebook.com/phillypolice/" target="_blank" class="social-card douyin">
            <div class="card-content">
              <el-icon class="platform-icon"><VideoPlay /></el-icon>
              <div class="platform-info">
                <h3>Philadelphia Police</h3>
                <p>@Facebook</p>
              </div>
              <div class="follower-count">
                <span class="count">15.2k</span>
                <span class="label">followers</span>
              </div>
            </div>
            <div class="card-footer">
              <span class="latest-post">Follow us on Facebook!</span>
            </div>
          </a>

          <a href="https://x.com/phillypolice" target="_blank" class="social-card xiaohongshu">
            <div class="card-content">
              <el-icon class="platform-icon"><Picture /></el-icon>
              <div class="platform-info">
                <h3>Philadelphia Police</h3>
                <p>@Twitter</p>
              </div>
              <div class="follower-count">
                <span class="count">18.3k</span>
                <span class="label">followers</span>
              </div>
            </div>
            <div class="card-footer">
              <span class="latest-post">The Official X Account of the Philadelphia Police Department. Please call 911 if you have an emergency.</span>
            </div>
          </a>
        </div>

        <div class="qr-code-section">
          <h3>Scan here!</h3>
          <div class="qr-codes">
            <div class="qr-item">
              <img src="/src/layout/youtube.jpg" alt="YouTube二维码" />
              <p>费城Police@Youtube</p>
            </div>
            <div class="qr-item">
              <img src="/src/layout/ins.jpg" alt="Instagram二维码" />
              <p>费城Police@Instagram</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Platform, ChatDotRound, VideoPlay, Picture } from '@element-plus/icons-vue'
import Sidebar from '@/components/Sidebar.vue'
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;

  .social-media-view {
    flex: 1;
    padding: 24px;
    height: 100%;
    background: linear-gradient(135deg, #eaf6ff 0%, #f5faff 100%);
    overflow-y: auto;

    .social-media-container {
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

      .social-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
        gap: 24px;
        margin-bottom: 48px;

        .social-card {
          display: block;
          text-decoration: none;
          background: #fff;
          border-radius: 16px;
          border: 1px solid #e3f1ff;
          padding: 24px;
          transition: all 0.3s ease;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 24px 0 #2699fb22;
          }

          .card-content {
            display: flex;
            align-items: center;
            gap: 16px;
            margin-bottom: 16px;

            .platform-icon {
              font-size: 32px;
              padding: 12px;
              border-radius: 12px;
              background: #eaf6ff;
              color: #2699fb;
            }

            .platform-info {
              flex: 1;

              h3 {
                margin: 0 0 4px 0;
                font-size: 18px;
                color: #3a4a6b;
              }

              p {
                margin: 0;
                font-size: 14px;
                color: #3a4a6b99;
              }
            }

            .follower-count {
              text-align: right;

              .count {
                display: block;
                font-size: 20px;
                font-weight: 600;
                color: #2699fb;
              }

              .label {
                font-size: 12px;
                color: #3a4a6b99;
              }
            }
          }

          .card-footer {
            padding-top: 16px;
            border-top: 1px solid #e3f1ff;

            .latest-post {
              font-size: 14px;
              color: #3a4a6b99;
            }
          }

          &.weibo {
            .platform-icon {
              background: #ffebf0;
              color: #ff2d55;
            }
          }

          &.wechat {
            .platform-icon {
              background: #e6f7e6;
              color: #07c160;
            }
          }

          &.douyin {
            .platform-icon {
              background: #000;
              color: #fff;
            }
          }

          &.xiaohongshu {
            .platform-icon {
              background: #fff0f0;
              color: #ff2442;
            }
          }
        }
      }

      .qr-code-section {
        text-align: center;
        padding-top: 40px;
        border-top: 1px solid #e3f1ff;

        h3 {
          font-size: 20px;
          color: #3a4a6b;
          margin: 0 0 24px 0;
        }

        .qr-codes {
          display: flex;
          justify-content: center;
          gap: 48px;

          .qr-item {
            text-align: center;

            img {
              width: 160px;
              height: 160px;
              border-radius: 8px;
              margin-bottom: 12px;
              border: 1px solid #e3f1ff;
            }

            p {
              margin: 0;
              font-size: 14px;
              color: #3a4a6b;
            }
          }
        }
      }
    }
  }
}
</style> 