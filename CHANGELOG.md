# 更新记录

## 1.19.2.9-A-fabric — 2026-11-28

- 移植至 Fabric 1.19.2：Fabric Loader 0.15.11 与 Fabric API 0.77.0+1.19.2，Loom 1.16.1 构建，Java 17。
- 数学库由 JOML 换回 `com.mojang.math`：矩阵按列主序手工写入缓冲区（新增 `Matrices` 辅助类），变换矩阵改用 `multiplyWithTranslation`/`multiply` 组合，四元数用轴向构造与 `mul` 累乘。
- `ItemDisplayContext` 换为 `ItemTransforms.TransformType`；`SpriteContents` 在 1.19.2 不存在，原始像素改经 `TextureAtlasSprite.mainImage` 的 Accessor 读取。
- `RenderType.end` 使用 1.19.2 的四参形式；`entityTranslucentCull` 仍存在，Iris 通道映射相应保留。
- 着色器仍为 `ShaderInstance`；1.19.2 无 `getShaderGlintAlpha`，附魔光效强度按 1.0 处理（光效由纹理矩阵滚动驱动）。
- 配置界面按 1.19.2 的 `PoseStack` 与 `CycleButton`/`OptionInstance.TooltipSupplier` 重写；命令与事件沿用 Fabric API。
- 冒烟测试改用 1.19.2 的世界创建 API（`LevelSettings`/`DataPackConfig`），世界预设改为平坦（`WorldPresets.FLAT` 配合 `createWorldGenSettings`）以对齐 1.20.1 的测试条件；移除 FPS 字段，因 1.19.2 `FrameTimer` 在取平均帧时长时会越界。

## 1.20.1.9-B-fabric — 2026-11-09

- 合入 Colin_101 的 Fabric 移植，构建升级至 Loom 1.16.1 / Gradle 9.6.1，增加生产环境冒烟测试。
- 派生着色器程序仅绑定有效的用户顶点属性，排除 `gl_VertexID` 等内建输入（同步上游 0.9-B）。
- 保留原生手持 RenderPass 的着色器与渲染通道（同步上游 0.9-B）。
- 依次请求 OpenGL 4.6 至 3.3 核心上下文，避免原版 3.2 上下文使实例化在 NVIDIA 驱动下整体停用；`-Dcarbon.vanillaContext=true` 恢复原版请求。
- 修复掉落物光照：此版本原版光照方向位于视图空间，专用管线的法线未同步旋转，亮度随视角偏移。
- 修复生产环境反射 `Item.isFoil` 时使用开发名的问题，动态光效判定恢复正常。
- 含半透明像素的物品恢复原版排序，不再按剪切渲染；网格构建失败的模型记入拒绝列表，不再逐帧重试。
- 断线时的 GL 资源回到渲染线程释放；`/carbon config` 改为聊天框关闭后打开。
- Iris 内部类按版本定位；缺少所需接口的旧版 Iris 在启用光影包时回退原版渲染。
- 模组图标与封面沿用上游的碳六元环，右下角加入表示 Fabric 版本的织布；清理仓库中的测试资料与发布文案。

## 1.20.1.9-A-fabric — 2026-11-07

- 移植至 Fabric：Fabric Loader 0.15+ 与 Fabric API 0.92.12+1.20.1，Loom 1.7.4 构建，Java 17。
- Mod Menu 集成：模组列表“配置”按钮打开设置界面（Mod Menu 为可选依赖，未安装时功能不受影响）。
- 配置改为内置轻量读写器，键名与 Forge 版一致，自动迁移旧配置文件；`/carbon config` 提供配置界面。
- 渲染事件改用 Fabric `WorldRenderEvents`（START/AFTER_ENTITIES/END），资源重载、断线与关停监听改用 Fabric 生命周期 API。
- 客户端命令改用 Fabric Client Command API v2；`/carbon stats` 输出与 Forge 版一致。
- 原版 1.20.1 无掉落物散布/浮动开关字段，实例化按原版默认行为处理。
- Forge 扩展点（getRenderPasses/getRenderTypes/IClientItemExtensions）替换为原版等价检查，新增 SpriteContents、VertexFormat 与 LevelRenderer 视锥的 Accessor Mixin，ItemRenderer.renderModelLists 通过 Invoker 调用。

## 1.20.1.9-A — 2026-11-07

- 将实体列表入口从独占 Redirect 改为可组合的 WrapOperation，消除与 Chloride 的注入冲突；发布 Jar 内置 MixinExtras 0.3.5。
- 在 Chloride 完成实体列表筛选后执行实例化，避免绕过实体数量限制；筛选列表变化时刷新缓存与待更新队列。
- 保留现有加载器最低要求、物理化效果与 2 毫秒默认缓存更新预算。
- 与 Embeddium 0.3.31、Chloride 1.8.1 联装完成 1000 掉落物后台实例化验证，默认距离内 678 个实例合为 2 次绘制，OpenGL 错误为 0。

## 1.20.1.9 — 2026-11-04

- 修复光影下物理化掉落物仍以原版旋转投射阴影的问题，阴影使用与主画面一致的朝向、翻滚、接地高度与堆叠位置。
- 平面物品按旋转后的厚度逐层放置，避免副本共面闪烁；立体方块参考 [ItemPhysic Lite](https://github.com/CreativeMD/ItemPhysicLite/blob/1.21/src/main/java/team/creative/itemphysiclite/ItemPhysicLite.java) 使用约 ±0.15 格的有限散布与小幅高度差，取消整块高度逐层抬升。计算着色器、顶点回退与 Iris 阴影使用相同偏移。
- 统一物理朝向的角度单位，主画面与阴影均由实体朝向转换为弧度。
- 修复拾取动画副本被掉落物缓存接管而停留在原地的问题，物品与圆形阴影沿用原版拾取动画的提交坐标。
- 参考 ItemPhysic Lite 的落地规则，平面物品落地立即平放，立体物品停止翻滚并保留着地朝向，移除停止后的平滑回正。
- 保留已降低的加载器声明与 0.8 缓存更新预算。
- 视频制作目录 `release-video/` 排除 Git，保留本地文件。

## 1.20.1.8 — 2026-11-04

- 同步 0.8，默认保留 0.7 的跳过视锥与遮挡检查行为，距离限制始终有效，仅转向时继续复用场景。
- 新增 `cacheUpdateBudgetMs`，默认 2 毫秒，范围 0–20 毫秒，0 表示立即完成；过期物品排队分帧更新，实例与阴影准备完成后一起切换。
- 重建间复用方块光照与阴影接收面缓存，补充方块、光照、区块、物品状态和物理旋转的失效处理。
- 按实体 tick 与物品版本缓存接管资格和燃烧状态，避免未燃烧物品重复查询防火数据；不改变游戏 tick、碰撞或拾取。
- 加载器约束下调至 Forge 47.0.0 及以上（构建使用 47.4.22）。
- Forge 配置页加入预算滑块；仅对带 NBT 的已缓存物品检查原地 NBT 修改，避免遗漏失效。
- 构建、实机功能回归与单次性能成绩统一记录在主分支 0.8 多版本报告。

## 1.20.1.7 — 2026-11-03

- 同步主分支 0.4～0.7 的物品渲染功能，模组、命令和资源命名空间更名为 Carbon / `carbon`。
- 普通附魔模型与光效参与实例化，附魔状态按 tick 缓存并在物品数据变化时失效。
- 扩展至标准物品模型提交，保留调用者的姿态与光照；新增默认开启的 `optimizeDroppedItems`。
- 新增默认关闭的 GPU 物理旋转，保留局部翻滚轴、平滑落地与固定微小高度偏移。
- 保留地面阴影实例化、静止场景复用与可见性配置。
- 加入中英文配置翻译、SVG 封面和模组图标，迁移旧客户端配置。
- 保留 Forge 独立配置界面；光影访问集中在专用联动类。
- 修复 Oculus 光影下原生程序绑定缓存与实例化程序不同步导致的 Uniform 上传错误，普通、附魔、物理化和通用路径复查通过。
- 后台验证 10000 个无重力、无碰撞实体的单模组平均帧率，结果统一保存在主分支报告。

## 1.20.1.3 — 2026-11-02

- 优化帧时间稳定性，减少大量掉落物场景中的周期性重建开销。
- 静止物品的实例记录可跨 tick 复用，继续校验动画时钟、物品状态、光照和区块变化。
- 摄像机在未跨越物品渲染距离边界时复用实例记录，阴影距离衰减改由 GPU 计算。
- 仅让参与批处理的物品栈变化使缓存失效，减少无关背包操作的影响。
- 未变化的模型和阴影缓冲跳过内存比较与重复上传。
- 保留可变 NBT 的逐帧快照检查，正确处理 NBT 原地修改与附魔光效回退。
- 保留独立配置界面和 Embeddium 可见性检查开关，继续使用标准 Mixin，无内嵌第三方库。
- 修正干净构建复用编译缓存时可能缺失 Mixin 映射文件的问题，确保正式包包含完整映射。

各分支的平均帧率与 1% low 对比统一保存在 `master` 分支的 `BENCHMARK.md`。
