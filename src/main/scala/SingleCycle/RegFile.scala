package SingleCycle
import chisel3._
import chisel3.util._

class RegFile extends Module {
  val io = IO(new Bundle {
    val read_reg_1 = Input(UInt(5.W))
    val read_reg_2 = Input(UInt(5.W))
    val des_reg    = Input(UInt(5.W))
    val write_data = Input(UInt(32.W))
    val reg_write  = Input(Bool())
    val read_data_1 = Output(UInt(32.W))
    val read_data_2 = Output(UInt(32.W))
  })

  val RegFile = RegInit(VecInit(Seq.fill(32)(0.U(32.W))))

  when(io.read_reg_1 =/= 0.U) {
    io.read_data_1 := RegFile(io.read_reg_1)
  } .otherwise {
    io.read_data_1 := 0.U
  }

  when(io.read_reg_2 =/= 0.U) {
    io.read_data_2 := RegFile(io.read_reg_2)
  } .otherwise {
    io.read_data_2 := 0.U
  }

  when(io.reg_write && (io.des_reg =/= 0.U)) {
    RegFile(io.des_reg) := io.write_data
  }
}
