package SingleCycle

import chisel3._
import chisel3.util._

case class Parameters(dataWidth: Int, addrWidth: Int)

class DataMem(params: Parameters) extends Module {
  val io = IO(new Bundle {
    val addr     = Input(UInt(params.addrWidth.W))
    val data_in  = Input(UInt(params.dataWidth.W))
    val wr_en    = Input(Bool())
    val data_out = Output(UInt(params.dataWidth.W))
  })

  // 1. Increase depth to 1024 so address 100 fits
  val memory = Mem(1024, UInt(params.dataWidth.W))

  // 2. Use word-alignment (Shift right by 2)
  val index = io.addr >> 2

  // Memory Operations
  io.data_out := memory.read(index)

  when(io.wr_en) {
    memory.write(index, io.data_in)
  }
}
