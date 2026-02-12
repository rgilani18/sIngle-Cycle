package SingleCycle
import chisel3._
import chisel3.util._

class IMME extends Module {
  val io = IO(new Bundle {
    val instr = Input(UInt(32.W))
    val iimmd_se = Output(UInt(32.W))
    val simmd_se = Output(UInt(32.W))
    val sbimmd_se = Output(UInt(32.W))
    val uimmd_se = Output(UInt(32.W))
    val ujimmd_se = Output(UInt(32.W))
    val pc = Input(UInt(32.W))

  })

  // Default outputs
  io.iimmd_se := 0.U
  io.simmd_se := 0.U
  io.sbimmd_se := 0.U
  io.uimmd_se := 0.U
  io.ujimmd_se := 0.U

  // I-type: bits [31:20]
  io.iimmd_se := Cat(Fill(20, io.instr(31)), io.instr(31,20))

  // S-type: bits [31:25 | 11:7]
  io.simmd_se := Cat(Fill(20, io.instr(31)), io.instr(31,25), io.instr(11,7))

  // SB-type: bits [31 | 7 | 30:25 | 11:8 | 0]
  io.sbimmd_se := Cat(Fill(19, io.instr(31)), io.instr(31), io.instr(7),
                      io.instr(30,25), io.instr(11,8), 0.U(1.W))
<<<<<<< HEAD
  io.uimmd_se := Cat(io.instr(31, 12), Fill(12, 0.U))
  
=======
  io.uimmd_se := io.instr(31, 12)

>>>>>>> 8396087d2b87e69fdee8f371132dbd739b828edb
  // UJ-type: bits [31 | 19:12 | 20 | 30:21 | 0]
  io.ujimmd_se := Cat(
    Fill(11, io.instr(31)),
    io.instr(31),
    io.instr(19, 12),
    io.instr(20),
    io.instr(30, 21),
    0.U(1.W)
  )
}
