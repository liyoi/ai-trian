world（VIO 常用）

出处：VINS-Fusion、MSCKF、Elbrus 等基于 VIO 的系统

定义：

惯性参考系，通常在系统初始化时由 IMU 的第一帧姿态定义

以第一帧（或初始化时刻）的相机/IMU 位姿作为原点

不具备重定位能力（丢失跟踪后重新初始化，world 坐标系会重置）

特点：

适合纯 VIO，保证连续性即可

一旦重启/重定位，world 就可能不一致

🔹 map（SLAM 常用）

出处：ORB-SLAM、Cartographer、LOAM 等基于 SLAM/建图的系统

定义：

全局地图坐标系，是 SLAM 优化后的全局一致参考框架

原点通常在第一次启动时设定，但可以通过 回环检测/闭环优化 调整整个坐标系

特点：

能随着 SLAM 优化不断修正，全局一致性好

支持重定位（即便丢失 tracking，也能在 map 中重新找回）