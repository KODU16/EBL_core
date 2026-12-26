# EBL 舰装配方与交易

数据终端在工作台合成。上排中间放玻璃板，中排按铁锭、红石粉、铁锭排列，下排中间放铜锭。

## 回收与生产

同级马达和传感器、泵和电力活塞、传送带模块和机械臂、力场发生器和发射器，任一组在工作台产出 1 枚模块。组装机增加 2 个铁锭，产出 2 枚。2×2 摆放四枚同级模块升一级。

| 等级 | EU/t | 秒 |
|---|---:|---:|
| LV | 30 | 4 |
| MV | 120 | 5 |
| HV | 480 | 6 |
| EV | 1920 | 7 |
| IV | 7680 | 8 |
| LUV | 30720 | 9 |
| ZPM | 122880 | 10 |

## 舰装工作台配方

上下各一枚表列模块，左右各一枚铁锭，正中放表列材料。每次产出一件。

| AeroIE 物品 | 模块等级 | 中心材料 |
|---|---|---|
| vsie:control_seat | LV | minecraft:minecart |
| vsie:linker | LV | minecraft:compass |
| vsie:basic_screen | LV | minecraft:glass |
| vsie:small_energy_battery | LV | minecraft:redstone_block |
| vsie:small_fueltank | LV | minecraft:bucket |
| vsie:basic_thruster | LV | minecraft:piston |
| vsie:ammo_box | LV | minecraft:chest |
| vsie:redstone_relay | LV | minecraft:repeater |
| vsie:vehicle_control_seat | LV | minecraft:saddle |
| vsie:iff | LV | minecraft:name_tag |
| vsie:basic_vector_thruster | MV | minecraft:sticky_piston |
| vsie:medium_energy_battery | MV | minecraft:redstone_block |
| vsie:medium_fueltank | MV | minecraft:bucket |
| vsie:small_laser_turret | MV | minecraft:amethyst_shard |
| vsie:infra_knife_accelerator | MV | minecraft:quartz |
| vsie:basic_missile_launcher | MV | minecraft:dispenser |
| vsie:basic_ciws | MV | minecraft:observer |
| vsie:aeroie_custom_crafting_bench | MV | minecraft:crafting_table |
| vsie:medium_thruster | HV | minecraft:piston |
| vsie:medium_laser_turret | HV | minecraft:amethyst_shard |
| vsie:particle_turret | HV | minecraft:ender_pearl |
| vsie:shield_tool | HV | minecraft:compass |
| vsie:large_energy_battery | EV | minecraft:redstone_block |
| vsie:large_fueltank | EV | minecraft:bucket |
| vsie:large_thruster | EV | minecraft:piston |
| vsie:shield_generator | EV | minecraft:shield |
| vsie:heavy_laser_turret | IV | minecraft:amethyst_shard |
| vsie:heavy_electromagnet_turret | IV | minecraft:iron_block |
| vsie:arc_emitter | IV | minecraft:lightning_rod |
| vsie:cenix_plasma_cannon | IV | minecraft:blaze_rod |
| vsie:warp_data_chip | LUV | minecraft:ender_pearl |

## 舰船与随舰交易

数据终端出售轻型舰（24 MV）、轻型货船（32 HV）、Falco（48 EV）。在主世界或初始星系面向空旷区域，4 秒内点击两次完成订单。自备能源和弹药。

世界等级 2 时有机会刷新 NPC 轻型货船。从任一侧舱门进入，空手右键中央通道的双箭头方块。库存按船共享。

| 交付 | 获得 | 每船限购 |
|---|---|---:|
| 1 × gtceu:lv_electric_motor | 1 × ebl_core:lv_ship_module | 12 |
| 1 × gtceu:mv_electric_pump | 1 × ebl_core:mv_ship_module | 8 |
| 1 × gtceu:hv_sensor | 1 × ebl_core:hv_ship_module | 6 |
| 8 × gtceu:steel_plate | 1 × ebl_core:lv_ship_module | 12 |
| 12 × minecraft:gold_ingot | 1 × ebl_core:lv_ship_module | 6 |
| 1 × ebl_core:lv_ship_module | 16 × minecraft:golden_carrot | 8 |
| 1 × ebl_core:lv_ship_module | 1 × vsie:basic_thruster | 8 |
| 1 × ebl_core:lv_ship_module | 1 × vsie:small_energy_battery | 4 |
| 3 × ebl_core:lv_ship_module | 1 × ebl_core:mv_ship_module | 12 |
| 1 × ebl_core:mv_ship_module | 1 × vsie:basic_vector_thruster | 6 |
| 3 × ebl_core:mv_ship_module | 1 × ebl_core:hv_ship_module | 8 |
| 6 × ebl_core:hv_ship_module | 1 × vsie:shield_generator | 2 |
| 6 × ebl_core:iv_ship_module | 1 × vsie:warp_data_chip | 2 |

## 星门任务

GT 原有产线可制造 ZPM 组装机。另一种配方以 IV 组装机为中心，四角各放一枚 ZPM 模块，左右各放一枚 LuV 模块，上下各放一枚 IV 模块。

到初始星系太空，通过星门任务提交一台 ZPM 组装机和额外四枚 ZPM 模块。提交后全存档开放初始星系的出站跃迁。驾驶舰船靠近星门至小于 200 格，使用 DeepSpace 跃迁控制。
