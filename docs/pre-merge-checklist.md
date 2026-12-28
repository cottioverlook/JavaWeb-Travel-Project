# JavaWeb-Travel-Project 合并前检查

**待 Silva 决定是否合并。** [查看完整差异](https://github.com/cottioverlook/JavaWeb-Travel-Project/compare/main...refactor/portfolio) · [查看分支说明](../README.md)

## 合并范围与风险

- [README.md](../README.md) 增加两笔订单对照、状态图和接口核对步骤。
- [流程封面](flow.svg) 画出模拟支付后退款的路径。后端接口、数据库和权限未变。
- 前端 `Pay.vue`、`UserCenter.vue` 增加酒店暂不支付、取消和模拟退款入口，修复取消接口漏导入。`HotelList.vue`、`HotelDetail.vue` 使用 `public/demo-hotel/` 下的三张本地示意图。

**风险**　演示初始化可能刷新数据，只能指向空的本地演示库。退款状态不会触发真实资金流动。若与另一个项目的 Docker 演示同时启动，注意 8080 端口冲突。

- [ ] 预览 SVG、Mermaid 和“本地演示环境”锚点，确认控制器、服务和 Mapper 链接能打开。
- [ ] 按 README 启动独立 MySQL、Spring Boot 和 Vue。只在本地演示环境开启示例数据和模拟支付，使用虚构账号与订单。
- [ ] 创建两笔测试订单。A 从 Pending 直接取消应为 Cancelled。B 模拟付款到 Paid 再取消应为 Refunded。刷新确认状态，重复取消应被拒绝。

## 浏览器实测

[房型及订单截图](../README.md#本地运行截图) 来自本次提交的前端和 `7182505c` 后端。2026-12-28 用本地演示账号在 Chromium 登录，酒店列表 10 张图和详情 3 张图均加载成功。按订单号核对了直接取消和模拟支付后退款两条路径，刷新后状态保持。`npm run build` 通过。

- [ ] 合并前复查两个操作的确认弹窗、失败提示及订单号遮挡。支付宝演示和机票、火车票退票未做浏览器回归。

## 合并决定

- [ ] 对照基线 `2b22777041`，确认差异仅包含上述文件和本清单。若 main 已更新，重新检查完整差异和冲突。
- [ ] 查看 CI 结果，未执行的测试按未验证记录。选择合并、暂缓或退回修改。
- [ ] 获批后如用 PR 合并，建议 squash 为一个提交并记录合并后的 SHA。合并前无需改动 main。

## 回滚

未合并时关闭 PR 或保留分支即可。合并后在已合并 PR 上选择 **Revert**，核对反向差异后通过新 PR 恢复。若按钮不可用，从最新 main 建立回滚分支，对 squash 提交执行 `git revert <实际提交SHA>`，对双亲合并提交先确认第一父提交为原 main，再用 `git revert -m 1 <合并SHA>`。提交回滚 PR，复核 README 和资源引用，保留后续无关修改。不要强推。
