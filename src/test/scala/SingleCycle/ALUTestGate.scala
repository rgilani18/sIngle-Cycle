package SingleCycle

import ALU._   

import chisel3._
import chisel3.util._
import org.scalatest._
import chiseltest._
import chiseltest.experimental.TestOptionBuilder._
import chiseltest.internal.VerilatorBackendAnnotation
import scala.util.Random

class ALUTestGate extends FreeSpec with ChiselScalatestTester {

  "perform correct operation work" in {
    test(new ALU) { c =>
  


      val array_op = Array(
        ALU_ADD, ALU_SUB, ALU_AND, ALU_OR, ALU_XOR,
        ALU_SLT, ALU_SLTU, ALU_SLL, ALU_SRL, ALU_SRA,
        ALU_LUI, ALU_AUIPC, ALU_COPY_A, ALU_COPY_B, ALU_XXX
      )
      for (i <- 0 until 100) {
        val src_a = Random.nextLong() & 0xFFFFFFFFL
        val src_b = Random.nextLong() & 0xFFFFFFFFL
        val op    = Random.nextInt(array_op.length)  
        val aluop = array_op(op)

        val result = aluop match {
          case ALU_ADD    => (src_a + src_b) & 0xFFFFFFFFL
          case ALU_SUB    => (src_a - src_b) & 0xFFFFFFFFL
          case ALU_AND    => src_a & src_b
          case ALU_OR     => src_a | src_b
          case ALU_XOR    => src_a ^ src_b
          case ALU_SLT    => if (src_a.toInt < src_b.toInt) 1L else 0L
          case ALU_SLTU   => if (src_a < src_b) 1L else 0L
          case ALU_SLL    => (src_a << (src_b & 0x1f)) & 0xFFFFFFFFL
          case ALU_SRL    => (src_a >>> (src_b & 0x1f)) & 0xFFFFFFFFL
          case ALU_SRA    => (src_a.toInt >> (src_b & 0x1f)) & 0xFFFFFFFFL
           case ALU_LUI    => (src_b << 12) & 0xFFFFFFFFL
          case ALU_AUIPC  => (0 + ((src_b << 12) & 0xFFFFFFFFL)) & 0xFFFFFFFFL
          case ALU_COPY_A => src_a
          case ALU_COPY_B => src_b
          case _          => 0L
        }

        c.io.in_A.poke(src_a.U)
        c.io.in_B.poke(src_b.U)
         c.io.pc.poke(0.U)    
        c.io.alu_Op.poke(aluop)

        c.clock.step(1)
        c.io.out.expect(result.U)
      }
    }
  }
}
