package net.client.input;

import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;
import net.java.games.input.Mouse;
import net.minecraft.client.MouseInput;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 真正的原始鼠标输入：不走 LWJGL2 的 {@code Mouse.getDX/getDY}（那条链路经过系统指针加速/缩放），
 * 而是用 JInput 直接读设备事件增量，再写回 {@link MouseInput#x}/{@link MouseInput#y}。
 *
 * <p>实现移植自 awruff/RawMouseInput（GPL-3.0），做了三处适配：
 * <ul>
 *   <li>本方映射里鼠标处理类叫 {@code net.minecraft.client.MouseInput}，采样方法叫 {@code updateMouse()}
 *       （上游是 {@code net.minecraft.client.input.MouseInput#tick()}），所以改成覆写 {@code updateMouse}；</li>
 *   <li>1.8.9 的 {@code updateMouse} 只有「x = getDX(); y = getDY()」两句，没有按键/光标逻辑，
 *       因此整段覆写不会丢功能，按键仍由 MinecraftClient 自己处理；</li>
 *   <li>上游把 {@code getPollData()} 直接截断成 int，慢速移动时小数部分每帧都被丢掉，会形成死区；
 *       这里用累加器保留小数余量，慢速移动也能逐帧累积出 1 像素。</li>
 * </ul>
 *
 * <p>增量符号沿用上游：JInput 的 Y 轴向下为正，所以要取反。
 */
public final class RawMouseInput extends MouseInput {

    /** 连续多少次「JInput 没动但 LWJGL 动了」后重新枚举设备。 */
    private static final int FAIL_LIMIT = 5;

    private final ControllerEnvironment environment;
    private final List<Mouse> mice = new ArrayList<Mouse>();

    private float carryX;
    private float carryY;
    private int fails;

    public RawMouseInput(ControllerEnvironment environment) {
        this.environment = environment;
        refresh();
    }

    public boolean hasDevices() {
        return !this.mice.isEmpty();
    }

    @Override
    public void updateMouse() {
        if (this.mice.isEmpty()) {
            refresh();
            if (this.mice.isEmpty()) {
                // 一个设备都没枚举到：退回原版链路，别把鼠标弄死
                super.updateMouse();
                return;
            }
        }

        float rawX = 0.0F;
        float rawY = 0.0F;
        for (Iterator<Mouse> it = this.mice.iterator(); it.hasNext(); ) {
            Mouse mouse = it.next();
            if (!mouse.poll()) {
                // 设备被拔掉/切换了：移出列表，下一轮再补
                it.remove();
                continue;
            }
            rawX += mouse.getX().getPollData();
            rawY += mouse.getY().getPollData();
        }

        if (this.mice.isEmpty()) {
            super.updateMouse();
            return;
        }

        boolean movement = rawX != 0.0F || rawY != 0.0F;
        if (!movement) {
            // 指针被别的东西挪动（切窗口、全屏切换、驱动重载）而 JInput 没收到事件时，
            // 连续几次就重新枚举一次设备。
            int lwjglX = org.lwjgl.input.Mouse.getDX();
            if (Math.abs(lwjglX) > 5) {
                if (++this.fails > FAIL_LIMIT) {
                    this.fails = 0;
                    refresh();
                }
            }
        } else {
            this.fails = 0;
        }

        this.carryX += rawX;
        this.carryY -= rawY;

        int stepX = (int) this.carryX;
        int stepY = (int) this.carryY;
        this.carryX -= stepX;
        this.carryY -= stepY;

        this.x = stepX;
        this.y = stepY;
    }

    /** 重新枚举一次鼠标设备；异常一律吞掉，调用方会退回原版链路。 */
    private void refresh() {
        this.mice.clear();
        try {
            for (Controller controller : this.environment.getControllers()) {
                if (controller instanceof Mouse) {
                    this.mice.add((Mouse) controller);
                }
            }
        } catch (Throwable ignored) {
            // 设备枚举失败：保持空列表
        }
    }
}
