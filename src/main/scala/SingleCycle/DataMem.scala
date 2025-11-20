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

  val memory = Mem(32, UInt(params.dataWidth.W))
  val read_data = Wire(UInt(params.dataWidth.W))

  // Default
  read_data := 0.U

  // Memory Operations
  when(io.wr_en) {
    memory.write(io.addr, io.data_in)
  } .otherwise {
    read_data := memory.read(io.addr)
  }

  io.data_out := read_data
}
