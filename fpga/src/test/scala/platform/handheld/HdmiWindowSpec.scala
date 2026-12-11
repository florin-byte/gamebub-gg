package platform.handheld

import chisel3._
import lib.util.EphemeralSimulator._
import net.gamebub.framework.interface.VideoScalerV0
import org.scalatest.funsuite.AnyFunSuite

/**
 * The HDMI picture (720x480) of a core with scaler modes: every screen pixel inside the picture must read
 * the framebuffer pixel of the mode's window it covers, and the picture must be the window at the largest
 * whole scale, centered. Checked along both axes: whole lines and whole columns through the picture, its
 * edges and the pixels just outside them.
 */
class HdmiWindowSpec extends AnyFunSuite {
  val (screenWidth, screenHeight) = (720, 480)
  val readDelay = 3

  def check(name: String, modes: Seq[VideoScalerV0.Mode], videoWidth: Int, videoHeight: Int,
            expected: Seq[(Int, Int, Int)]): Unit = test(name) {
    simulate(new HdmiWindow(modes, screenWidth, screenHeight, videoWidth, videoHeight, 10, 10, readDelay)) { dut =>
      for ((m, i) <- modes.zipWithIndex) {
        val g = HdmiWindow.geometry(m, screenWidth, screenHeight)
        assert((g.scale, g.offsetX, g.offsetY) == expected(i), s"geometry of mode $i")
        val (right, bottom) = (g.offsetX + m.width * g.scale, g.offsetY + m.height * g.scale)
        assert(g.offsetX >= 0 && g.offsetY >= 0 && right <= screenWidth && bottom <= screenHeight)
        dut.io.mode.poke(i.U)
        def at(px: Int, py: Int): Unit = {
          val inside = px >= g.offsetX && px < right && py >= g.offsetY && py < bottom
          // In bounds is asked for the pixel itself.
          dut.io.x.poke(px.U)
          dut.io.y.poke(py.U)
          dut.io.inBounds.expect(inside.B, s"mode $i bounds at $px,$py")
          if (inside && px >= readDelay) {
            // The address is asked readDelay clocks before the pixel.
            dut.io.x.poke((px - readDelay).U)
            val sx = (px - g.offsetX) / g.scale + m.x
            val sy = (py - g.offsetY) / g.scale + m.y
            dut.io.address.expect((sy * videoWidth + sx).U, s"mode $i address at $px,$py")
          }
        }
        val columns = Seq(0, g.offsetX - 1, g.offsetX, g.offsetX + 1, (g.offsetX + right) / 2, right - 1, right,
          screenWidth - 1).filter(c => c >= 0 && c < screenWidth).distinct
        val rows = Seq(0, g.offsetY - 1, g.offsetY, g.offsetY + 1, (g.offsetY + bottom) / 2, bottom - 1, bottom,
          screenHeight - 1).filter(r => r >= 0 && r < screenHeight).distinct
        for (py <- rows; px <- 0 until screenWidth) at(px, py)
        for (px <- columns; py <- 0 until screenHeight) at(px, py)
      }
    }
  }

  check("Game Gear: the 160x144 window and the extended picture",
    Seq(VideoScalerV0.Mode(0, 0, 160, 144), VideoScalerV0.Mode(0, 0, 256, 192)), 256, 192,
    Seq((3, 120, 24), (2, 104, 48)))
  check("Master System: 192, 224 and 240 lines",
    Seq(VideoScalerV0.Mode(0, 24, 256, 192), VideoScalerV0.Mode(0, 8, 256, 224), VideoScalerV0.Mode(0, 0, 256, 240)),
    256, 240, Seq((2, 104, 48), (2, 104, 16), (2, 104, 0)))
  check("no scaler: the whole framebuffer, as before",
    Seq(VideoScalerV0.Mode(0, 0, 240, 160)), 240, 160, Seq((3, 0, 0)))
}
