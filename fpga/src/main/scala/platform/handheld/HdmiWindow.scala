package platform.handheld

import chisel3._
import chisel3.util._
import net.gamebub.framework.interface.VideoScalerV0

/**
 * Where a pixel of the HDMI picture comes from in the framebuffer: the window of the current scaler mode at
 * the largest whole scale that fits the screen, centered. A core without a scaler gives one mode, the whole
 * framebuffer, which is the platform's integer scale as it always was.
 *
 * The Game Gear writes a 256x192 framebuffer with the 160x144 game picture at the top left; scaling the whole
 * framebuffer showed the game small in a corner, next to memory the core does not write.
 *
 * Combinational. `readDelay` is the number of clocks between the address and the pixel on the screen.
 */
class HdmiWindow(
  modes: Seq[VideoScalerV0.Mode],
  screenWidth: Int, screenHeight: Int,
  videoWidth: Int, videoHeight: Int,
  xWidth: Int, yWidth: Int,
  readDelay: Int,
) extends Module {
  val io = IO(new Bundle {
    val mode = Input(UInt(log2Ceil(modes.size.max(2)).W))
    val x = Input(UInt(xWidth.W))
    val y = Input(UInt(yWidth.W))
    val address = Output(UInt(log2Ceil(videoWidth * videoHeight).W))
    val inBounds = Output(Bool())
  })

  private val perMode = modes.map { m =>
    val g = HdmiWindow.geometry(m, screenWidth, screenHeight)
    require(g.scale >= 1, s"mode $m does not fit ${screenWidth}x$screenHeight")
    require(m.x + m.width <= videoWidth && m.y + m.height <= videoHeight, s"mode $m outside the framebuffer")
    val row = (io.y - g.offsetY.U) / g.scale.U + m.y.U
    val column = (io.x - g.offsetX.U + readDelay.U) / g.scale.U + m.x.U
    val address = (row * videoWidth.U + column)(io.address.getWidth - 1, 0)
    val inBounds = io.x >= g.offsetX.U && io.x < (g.offsetX + m.width * g.scale).U &&
      io.y >= g.offsetY.U && io.y < (g.offsetY + m.height * g.scale).U
    (address, inBounds)
  }
  // A mode number past the list shows the first mode.
  private val index = Mux(io.mode < modes.size.U, io.mode, 0.U)
  io.address := MuxLookup(index, perMode.head._1)(perMode.zipWithIndex.map { case (p, i) => i.U -> p._1 })
  io.inBounds := MuxLookup(index, perMode.head._2)(perMode.zipWithIndex.map { case (p, i) => i.U -> p._2 })
}

object HdmiWindow {
  case class Geometry(scale: Int, offsetX: Int, offsetY: Int)

  def geometry(m: VideoScalerV0.Mode, screenWidth: Int, screenHeight: Int): Geometry = {
    val scale = (screenWidth / m.width).min(screenHeight / m.height)
    Geometry(scale, (screenWidth - m.width * scale) / 2, (screenHeight - m.height * scale) / 2)
  }
}
