package SingleCycle
import chisel3._
import chisel3.util._
import ALU._

class AluControl extends Module {
  val io = IO(new Bundle {
    val aluOp   = Input(UInt(2.W))   // from Control Unit
    val funct3  = Input(UInt(3.W))   // bits [14:12]
    val funct7  = Input(UInt(7.W))   // bits [31:25]
    val opcode  = Input(UInt(7.W))   // bits [6:0] — used for LUI, AUIPC, JAL, JALR
    val aluCtrl = Output(UInt(5.W))  // control signal to ALU
  })

  // Default output
  io.aluCtrl := ALU_XXX

<<<<<<< HEAD
  
  // ALU CONTROL LOGIC
  
=======
  // ============================================
  // ALU CONTROL LOGIC
  // ============================================
>>>>>>> 8396087d2b87e69fdee8f371132dbd739b828edb
  
  when(io.aluOp === 0.U) {
    // Load/Store → ADD (to calculate memory address)
    io.aluCtrl := ALU_ADD
  }
  .elsewhen(io.aluOp === 1.U) {
    // Branch → SUB (for comparison)
    io.aluCtrl := ALU_SUB
  }
  .elsewhen(io.aluOp === 2.U) {
    // R-type and I-type arithmetic/logical operations
    when(io.funct3 === 0.U) {
      // ADD/ADDI or SUB
      when(io.funct7 === 64.U) { 
        io.aluCtrl := ALU_SUB   // SUB (R-type only, funct7 = 0b0100000 = 64)
      }.otherwise { 
        io.aluCtrl := ALU_ADD   // ADD (R-type) / ADDI (I-type)
      }
    }
    .elsewhen(io.funct3 === 1.U) { 
      io.aluCtrl := ALU_SLL     // SLL (R-type) / SLLI (I-type)
    }
    .elsewhen(io.funct3 === 2.U) { 
      io.aluCtrl := ALU_SLT     // SLT (R-type) / SLTI (I-type) - signed comparison
    }
    .elsewhen(io.funct3 === 3.U) { 
      io.aluCtrl := ALU_SLTU    // SLTU (R-type) / SLTUI (I-type) - unsigned comparison
    }
    .elsewhen(io.funct3 === 4.U) { 
      io.aluCtrl := ALU_XOR     // XOR (R-type) / XORI (I-type)
    }
    .elsewhen(io.funct3 === 5.U) {
      // SRL/SRLI or SRA/SRAI
      when(io.funct7 === 64.U) { 
        io.aluCtrl := ALU_SRA   // SRA (R-type) / SRAI (I-type) - arithmetic shift
      }.otherwise { 
        io.aluCtrl := ALU_SRL   // SRL (R-type) / SRLI (I-type) - logical shift
      }
    }
    .elsewhen(io.funct3 === 6.U) { 
      io.aluCtrl := ALU_OR      // OR (R-type) / ORI (I-type)
    }
    .elsewhen(io.funct3 === 7.U) { 
      io.aluCtrl := ALU_AND     // AND (R-type) / ANDI (I-type)
    }
    .otherwise { 
      io.aluCtrl := ALU_XXX 
    }
  }
  .elsewhen(io.aluOp === 3.U) {
    // U-type and Jump instructions
    when(io.opcode === 55.U) { 
      io.aluCtrl := ALU_LUI       // LUI (0b0110111 = 55)
    }
    .elsewhen(io.opcode === 23.U) { 
      io.aluCtrl := ALU_AUIPC     // AUIPC (0b0010111 = 23)
    }
    .elsewhen(io.opcode === 111.U) { 
      io.aluCtrl := ALU_JAL       // JAL (0b1101111 = 111)
    }
    .elsewhen(io.opcode === 103.U) { 
      io.aluCtrl := ALU_JALR      // JALR (0b1100111 = 103)
    }
    .otherwise { 
      io.aluCtrl := ALU_XXX 
    }
  }
  .otherwise { 
    io.aluCtrl := ALU_XXX 
  }
}