package SingleCycle

import chisel3._
import chisel3.util._
import ALU._

class AluControl extends Module {
val io = IO(new Bundle {
val aluOp   = Input(UInt(2.W))   // from Control Unit
val funct3  = Input(UInt(3.W))   // bits [14:12]
val funct7  = Input(UInt(7.W))   // bits [31:25]
val opcode  = Input(UInt(7.W))   // bits [6:0] — used for LUI, AUIPC
val aluCtrl = Output(UInt(5.W))  // control signal to ALU
})

// Default output
io.aluCtrl := ALU_XXX

// ---------------- MAIN ALU CONTROL LOGIC ----------------
when(io.aluOp === 0.U) {       // Load/Store → ADD
  io.aluCtrl := ALU_ADD
}
.elsewhen(io.aluOp === 1.U) {  // Branch → SUB
  io.aluCtrl := ALU_SUB
}
.elsewhen(io.aluOp === 2.U) {  // R/I Type
  when(io.funct3 === 0.U) {
    when(io.funct7 === 64.U) { io.aluCtrl := ALU_SUB } // 0b0100000 = 64
    .otherwise { io.aluCtrl := ALU_ADD }
  }
  .elsewhen(io.funct3 === 7.U) { io.aluCtrl := ALU_AND }
  .elsewhen(io.funct3 === 6.U) { io.aluCtrl := ALU_OR  }
  .elsewhen(io.funct3 === 4.U) { io.aluCtrl := ALU_XOR }
  .elsewhen(io.funct3 === 1.U) { io.aluCtrl := ALU_SLL }
  .elsewhen(io.funct3 === 5.U) {
    when(io.funct7 === 64.U) { io.aluCtrl := ALU_SRA }
    .otherwise { io.aluCtrl := ALU_SRL }
  }
  .elsewhen(io.funct3 === 2.U) { io.aluCtrl := ALU_SLT }
  .elsewhen(io.funct3 === 3.U) { io.aluCtrl := ALU_SLTU }
  .otherwise { io.aluCtrl := ALU_XXX }
}
.elsewhen(io.aluOp === 3.U) {  // U-type
  when(io.opcode === 55.U) { io.aluCtrl := ALU_LUI }   // LUI = 0b0110111 = 55
  .elsewhen(io.opcode === 23.U) { io.aluCtrl := ALU_AUIPC } // AUIPC = 0b0010111 = 23
  .otherwise { io.aluCtrl := ALU_XXX }
}
.otherwise { io.aluCtrl := ALU_XXX }

}

