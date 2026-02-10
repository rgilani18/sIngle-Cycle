package SingleCycle
import chisel3._
import chisel3.util._


class JALR extends Module {
  val io = IO(new Bundle {
    val rs1      = Input(UInt(32.W))   
    val immd_se  = Input(UInt(32.W))  
    val jalr_out = Output(UInt(32.W))  
  })
  
  
  val target = io.rs1 + io.immd_se
  io.jalr_out := target & "hfffffffe".U
}