# 敌舰销毁爆炸兼容

EBL_core 1.0.1 在 Sable Spawner 的 onEnemyShipDestroyed 入口触发一次 Create Big Cannons 高爆弹使用的 ShellExplosion。适用于所有由 Sable Spawner 管理的敌舰蓝图与维度，只在战损达到各自数据包的销毁阈值时触发，FTL 撤退和寿命到期不触发。

中心为判定销毁时船体在世界坐标中的包围盒中心；半径为该包围盒 X、Y、Z 三轴长度最大值的一半。CBC 的实体伤害范围会把 entity power 乘以 2，因此传入半径的一半，使实际实体影响半径符合要求。

保留 CBC 高爆弹粒子、声音、实体伤害和击退。使用 KEEP、禁止方块进入爆炸清单的伤害计算器，并强制关闭 CBC 地形破坏与方块转换；不生成火焰。原有销毁后的残骸、积分和玩家保护流程继续执行。每个敌舰记录只触发一次，去重使用弱引用，避免保留历史记录。

兼容模组为可选依赖，只有 Sable Spawner、Sable 和 Create Big Cannons 同时存在才启用入口 Mixin。编译依赖位于 libs，未打入 EBL_core。

已使用 EBL 当前安装的 Sable Spawner 1.0.3、Sable 2.0.3、Create Big Cannons 5.11.6 进行编译；未启动游戏进行运行验证。
