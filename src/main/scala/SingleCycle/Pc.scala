package SingleCycle
import chisel3._
import chisel3.util._

class Pc extends Module {
  val io = IO(new Bundle {
    val in       = Input(UInt(32.W))   // next PC input
    val pc_out   = Output(UInt(32.W))  // current PC value
    val pc_out4  = Output(UInt(32.W))  // PC + 4 (next sequential)
  })

  val reg = RegInit(0.U(32.W))         // initialize PC = 0

  reg := io.in                         // update PC with new address

  io.pc_out := reg                     // output current PC
  io.pc_out4 := reg + 4.U              // output PC + 4
}
