package SingleCycle
import chisel3._
import chisel3.util._

object ALU {
  val ALU_ADD    = 0.U(5.W)
  val ALU_SUB    = 1.U(5.W)
  val ALU_AND    = 2.U(5.W)
  val ALU_OR     = 3.U(5.W)
  val ALU_XOR    = 4.U(5.W)
  val ALU_SLT    = 5.U(5.W)
  val ALU_SLTU   = 6.U(5.W)
  val ALU_SLL    = 7.U(5.W)
  val ALU_SRL    = 8.U(5.W)
  val ALU_SRA    = 9.U(5.W)
  val ALU_LUI    = 10.U(5.W)
  val ALU_AUIPC  = 11.U(5.W)
  val ALU_COPY_A = 12.U(5.W)
  val ALU_COPY_B = 13.U(5.W)
  val ALU_XXX    = 31.U(5.W)
}
import ALU._

class ALU extends Module {
  val io = IO(new Bundle {
    val in_A   = Input(UInt(32.W))
    val in_B   = Input(UInt(32.W))
    val pc     = Input(UInt(32.W))
    val alu_Op = Input(UInt(5.W))
    val out    = Output(UInt(32.W))
    val sum    = Output(UInt(32.W))
  })

  io.out := 0.U
  io.sum := io.in_A + io.in_B

  val shamt = io.in_B(4,0)

  switch(io.alu_Op) {
    is(ALU_ADD)    { io.out := io.in_A + io.in_B }
    is(ALU_SUB)    { io.out := io.in_A - io.in_B }
    is(ALU_AND)    { io.out := io.in_A & io.in_B }
    is(ALU_OR)     { io.out := io.in_A | io.in_B }
    is(ALU_XOR)    { io.out := io.in_A ^ io.in_B }
    is(ALU_SLT)    { io.out := (io.in_A.asSInt < io.in_B.asSInt).asUInt }
    is(ALU_SLTU)   { io.out := (io.in_A < io.in_B).asUInt }  
    is(ALU_SLL)    { io.out := io.in_A << shamt }
    is(ALU_SRL)    { io.out := io.in_A >> shamt }
    is(ALU_SRA)    { io.out := (io.in_A.asSInt >> shamt).asUInt }
    is(ALU_LUI)    { io.out := io.in_B << 12 }
    is(ALU_AUIPC)  { io.out := io.pc + (io.in_B << 12) }
    is(ALU_COPY_A) { io.out := io.in_A }
    is(ALU_COPY_B) { io.out := io.in_B }
    is(ALU_XXX)    { io.out := 0.U }
  }
}
