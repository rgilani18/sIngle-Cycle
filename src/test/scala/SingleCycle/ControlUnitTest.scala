package SingleCycle

import chisel3._
import chiseltest._
import org.scalatest._

class ControlUnitTest extends FreeSpec with ChiselScalatestTester {

  "Control Unit should generate correct control signals for each opcode" in {
    test(new ControlUnit) { c =>

      // Helper to check all control signals
      def checkControl(
          opcode: UInt,
          reg_write: Boolean,
          mem_write: Boolean,
          mem_read: Boolean,
          mem_to_reg: Boolean,
          alu_src: Boolean,
          branch: Boolean,
          jump: Boolean,
          alu_op: UInt
      ): Unit = {
        c.io.opcode.poke(opcode)
        c.clock.step(1)
        c.io.reg_write.expect(reg_write.B)
        c.io.mem_write.expect(mem_write.B)
        c.io.mem_read.expect(mem_read.B)
        c.io.mem_to_reg.expect(mem_to_reg.B)
        c.io.alu_src.expect(alu_src.B)
        c.io.branch.expect(branch.B)
        c.io.jump.expect(jump.B)
        c.io.alu_op.expect(alu_op)
      }

      // -----------------------
      // Test each instruction type
      // -----------------------

      // R-type: ALU operations (ADD, SUB, etc.)
      checkControl(
        Opcode.R_TYPE, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = false, branch = false, jump = false,
        alu_op = "b10".U
      )

      // I-type: ALU immediate
      checkControl(
        Opcode.I_TYPE, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = true, branch = false, jump = false,
        alu_op = "b10".U
      )

      // LOAD: lw
      checkControl(
        Opcode.LOAD, reg_write = true, mem_write = false, mem_read = true,
        mem_to_reg = true, alu_src = true, branch = false, jump = false,
        alu_op = "b00".U
      )

      // S-type: sw
      checkControl(
        Opcode.S_TYPE, reg_write = false, mem_write = true, mem_read = false,
        mem_to_reg = false, alu_src = true, branch = false, jump = false,
        alu_op = "b00".U
      )

      // B-type: beq, bne, etc.
      checkControl(
        Opcode.B_TYPE, reg_write = false, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = false, branch = true, jump = false,
        alu_op = "b01".U
      )

      // JAL
      checkControl(
        Opcode.JAL, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = false, branch = false, jump = true,
        alu_op = "b00".U
      )

          // JALR
      checkControl(
        Opcode.JALR, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = true, branch = false, jump = true,
        alu_op = "b00".U
      )

      

      // LUI
      checkControl(
        Opcode.LUI, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = true, branch = false, jump = false,
        alu_op = "b11".U
      )

      // AUIPC
      checkControl(
        Opcode.AUIPC, reg_write = true, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = true, branch = false, jump = false,
        alu_op = "b11".U
      )

      // Unknown opcode → defaults
      checkControl(
        "b1111111".U, reg_write = false, mem_write = false, mem_read = false,
        mem_to_reg = false, alu_src = false, branch = false, jump = false,
        alu_op = 0.U
      )





    
    }
  }
}
