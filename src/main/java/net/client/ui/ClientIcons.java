package net.client.ui;

import java.util.HashMap;
import java.util.Map;

/**
 * 设置分组图标（Material Icons 名称）。
 *
 * <p>1.0.4：旧实现只覆盖了 200~226，227 之后的分组（面包屑 / 跳跃圆环 / 击杀特效 / 热键栏 /
 * 伪装 / 物品栏 / HUD 主题 / 战斗）全都掉到兜底的 「settings」齿轮，出现「面包屑明明是
 * 视觉效果却显示设置图标」的问题。这里改成按分组 id 查表，把 1.0.3 之后新增的分组都补上。</p>
 */
public final class ClientIcons {
   private static final Map<Integer, String> GROUP_ICONS = new HashMap<>();

   static {
      put(200, "gesture");        // 旧动画
      put(201, "healing");        // 受击反馈
      put(202, "wb_sunny");       // 亮度
      put(203, "waves");          // 视角摇晃
      put(204, "directions_run"); // 疾跑
      put(205, "visibility");     // FOV
      put(206, "auto_awesome");   // 附魔光效
      put(207, "cloud");          // 迷雾
      put(208, "crop_free");      // 方块高亮
      put(209, "badge");          // 名字标签
      put(210, "chat");           // 聊天框
      put(211, "format_list_numbered"); // 计分板
      put(212, "thunderstorm");   // 天气
      put(213, "schedule");       // 世界时间
      put(214, "mouse");          // 鼠标灵敏度
      put(215, "blur_on");        // 动态模糊
      put(218, "inventory_2");    // 真实掉落物
      put(219, "my_location");    // 准星
      put(220, "tune");           // UI 选项
      put(221, "animation");      // 动画
      put(222, "auto_awesome");   // 受击残影
      put(223, "pan_tool");       // 第一人称手臂
      put(224, "360");            // 自由视角
      put(225, "grain");          // 粒子
      put(226, "square");         // 玻璃
      put(227, "eco");            // 苹果皮
      put(228, "layers");         // 面包屑
      put(229, "radio_button_checked"); // 跳跃圆环
      put(230, "bolt");           // 击杀特效
      put(232, "dashboard");      // 现代热键栏
      put(234, "vpn_key");        // 客户端伪装
      put(235, "grid_view");      // 物品栏设置
      put(236, "palette");        // HUD 主题
      put(237, "shield");         // 战斗
      put(238, "text_fields");    // 字体
   }

   private ClientIcons() {
   }

   private static void put(int id, String icon) {
      GROUP_ICONS.put(id, icon);
   }

   public static String group(int groupId) {
      String icon = GROUP_ICONS.get(groupId);
      return icon == null ? "settings" : icon;
   }
}
