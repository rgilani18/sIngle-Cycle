package SingleCycle

import chisel3._
import chisel3.util._

class BranchControl extends  Module {
   val io = IO(new Bundle{
  val fnct3   = Input(UInt(3.W))     // funct3 field (000–111)
  val branch  = Input(Bool())        // branch enable signal
  val arg_x   = Input(UInt(32.W))    // first operand
  val arg_y   = Input(UInt(32.W))    // second operand
  val br_taken = Output(Bool())      // branch decision output
})



  // Default: branch not taken
  io.br_taken := false.B

  when(io.branch) {
    switch(io.fnct3) {
      is("b000".U) { io.br_taken := (io.arg_x === io.arg_y) }                         // BEQ
      is("b001".U) { io.br_taken := (io.arg_x =/= io.arg_y) }                         // BNE
      is("b100".U) { io.br_taken := (io.arg_x.asSInt < io.arg_y.asSInt) }             // BLT (signed)
      is("b101".U) { io.br_taken := (io.arg_x.asSInt >= io.arg_y.asSInt) }            // BGE (signed)
      is("b110".U) { io.br_taken := (io.arg_x < io.arg_y) }                           // BLTU (unsigned)
      is("b111".U) { io.br_taken := (io.arg_x >= io.arg_y) }                          // BGEU (unsigned)
    }
  }
}
