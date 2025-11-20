package SingleCycle

import chisel3._
import chisel3.util._
import chiseltest._
import org.scalatest._
import ALU._

class AluControlTest extends FreeSpec with ChiselScalatestTester {

"ALU Control should generate correct control signals" in {
test(new AluControl) { c =>

  def checkCase(aluOp: UInt, funct3: UInt, funct7: UInt, opcode: UInt, expected: UInt): Unit = {
    c.io.aluOp.poke(aluOp)
    c.io.funct3.poke(funct3)
    c.io.funct7.poke(funct7)
    c.io.opcode.poke(opcode)
    c.clock.step(1)
    c.io.aluCtrl.expect(expected)
  }

  println("✅ Testing ALU Control Logic...")

  // ----------------
  // aluOp = 00 (Load / Store)
  // ----------------
  checkCase(0.U(2.W), 0.U(3.W), 0.U(7.W), 0.U(7.W), ALU_ADD)

  // ----------------
  // aluOp = 01 (Branch)
  // ----------------
  checkCase(1.U(2.W), 0.U(3.W), 0.U(7.W), 0.U(7.W), ALU_SUB)

  // ----------------
  // aluOp = 10 (R/I Type)
  // ----------------
  // ADD
  checkCase(2.U(2.W), 0.U(3.W), 0.U(7.W), 51.U(7.W), ALU_ADD)
  // SUB
  checkCase(2.U(2.W), 0.U(3.W), 64.U(7.W), 51.U(7.W), ALU_SUB)
  // AND
  checkCase(2.U(2.W), 7.U(3.W), 0.U(7.W), 51.U(7.W), ALU_AND)
  // OR
  checkCase(2.U(2.W), 6.U(3.W), 0.U(7.W), 51.U(7.W), ALU_OR)
  // XOR
  checkCase(2.U(2.W), 4.U(3.W), 0.U(7.W), 51.U(7.W), ALU_XOR)
  // SLL
  checkCase(2.U(2.W), 1.U(3.W), 0.U(7.W), 51.U(7.W), ALU_SLL)
  // SRL
  checkCase(2.U(2.W), 5.U(3.W), 0.U(7.W), 51.U(7.W), ALU_SRL)
  // SRA
  checkCase(2.U(2.W), 5.U(3.W), 64.U(7.W), 51.U(7.W), ALU_SRA)
  // SLT
  checkCase(2.U(2.W), 2.U(3.W), 0.U(7.W), 51.U(7.W), ALU_SLT)
  // SLTU
  checkCase(2.U(2.W), 3.U(3.W), 0.U(7.W), 51.U(7.W), ALU_SLTU)

  // ----------------
  // aluOp = 11 (U-type: LUI, AUIPC)
  // ----------------
  // LUI
  checkCase(3.U(2.W), 0.U(3.W), 0.U(7.W), 55.U(7.W), ALU_LUI)
  // AUIPC
  checkCase(3.U(2.W), 0.U(3.W), 0.U(7.W), 23.U(7.W), ALU_AUIPC)

  // ----------------
  // Default / Invalid Path
  // ----------------
  checkCase(3.U(2.W), 0.U(3.W), 127.U(7.W), 127.U(7.W), ALU_XXX)

  println("✅ ALU Control Test Completed Successfully!")
}


}
}
