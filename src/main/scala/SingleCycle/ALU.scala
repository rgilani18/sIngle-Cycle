package SingleCycle
import chisel3._
import chisel3.util._

object ALU {
  val ALU_ADD    = 0.U(5.W)
  val ALU_ADDI   = 1.U(5.W)
  val ALU_SUB    = 2.U(5.W)
  val ALU_SUBI   = 3.U(5.W)
  val ALU_AND    = 4.U(5.W)
  val ALU_ANDI   = 5.U(5.W)
  val ALU_OR     = 6.U(5.W)
  val ALU_ORI    = 7.U(5.W)
  val ALU_XOR    = 8.U(5.W)
  val ALU_XORI   = 9.U(5.W)
  val ALU_SLT    = 10.U(5.W)
  val ALU_SLTI   = 11.U(5.W)
  val ALU_SLTU   = 12.U(5.W)
  val ALU_SLTUI  = 13.U(5.W)
  val ALU_SLL    = 14.U(5.W)
  val ALU_SLLI   = 15.U(5.W)
  val ALU_SRL    = 16.U(5.W)
  val ALU_SRLI   = 17.U(5.W)
  val ALU_SRA    = 18.U(5.W)
  val ALU_SRAI   = 19.U(5.W)
  val ALU_LUI    = 20.U(5.W)
  val ALU_AUIPC  = 21.U(5.W)
  val ALU_JAL    = 22.U(5.W)
  val ALU_JALR   = 25.U(5.W)
  val ALU_COPY_A = 26.U(5.W)
  val ALU_COPY_B = 27.U(5.W)
  val ALU_XXX    = 28.U(5.W)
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
  
  val shamt = io.in_B(4, 0)
  
  switch(io.alu_Op) {
    is(ALU_ADD)     { io.out := io.in_A + io.in_B }
    is(ALU_ADDI)    { io.out := io.in_A + io.in_B }
    is(ALU_SUB)     { io.out := io.in_A - io.in_B }
    is(ALU_SUBI)    { io.out := io.in_A - io.in_B }
    is(ALU_AND)     { io.out := io.in_A & io.in_B }
    is(ALU_ANDI)    { io.out := io.in_A & io.in_B }
    is(ALU_OR)      { io.out := io.in_A | io.in_B }
    is(ALU_ORI)     { io.out := io.in_A | io.in_B }
    is(ALU_XOR)     { io.out := io.in_A ^ io.in_B }
    is(ALU_XORI)    { io.out := io.in_A ^ io.in_B }
    is(ALU_SLT)     { io.out := (io.in_A.asSInt < io.in_B.asSInt).asUInt }
    is(ALU_SLTI)    { io.out := (io.in_A.asSInt < io.in_B.asSInt).asUInt }
    is(ALU_SLTU)    { io.out := (io.in_A < io.in_B).asUInt }
    is(ALU_SLTUI)   { io.out := (io.in_A < io.in_B).asUInt }
    is(ALU_SLL)     { io.out := io.in_A << shamt }
    is(ALU_SLLI)    { io.out := io.in_A << shamt }
    is(ALU_SRL)     { io.out := io.in_A >> shamt }
    is(ALU_SRLI)    { io.out := io.in_A >> shamt }
    is(ALU_SRA)     { io.out := (io.in_A.asSInt >> shamt).asUInt }
    is(ALU_SRAI)    { io.out := (io.in_A.asSInt >> shamt).asUInt }
    is(ALU_LUI)     { io.out := io.in_B << 12 }
    is(ALU_AUIPC)   { io.out := io.pc + (io.in_B << 12) }
    is(ALU_JAL)     { io.out := io.pc + 4.U }
    is(ALU_JALR)    { io.out := io.pc + 4.U }
    is(ALU_COPY_A)  { io.out := io.in_A }
    is(ALU_COPY_B)  { io.out := io.in_B }
    is(ALU_XXX)     { io.out := 0.U }
  }
}