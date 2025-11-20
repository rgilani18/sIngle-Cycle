package SingleCycle

import chisel3._
import chiseltest._
import org.scalatest._

class RegFileTest extends FreeSpec with ChiselScalatestTester {

  "Register File should read and write correctly" in {
    test(new RegFile) { c =>

      // Helper function for writing to register
      def writeReg(addr: Int, value: Int): Unit = {
        c.io.des_reg.poke(addr.U)
        c.io.write_data.poke(value.U)
        c.io.reg_write.poke(true.B)
        c.clock.step(1)
        c.io.reg_write.poke(false.B)
      }

      // Helper function for reading from registers
      def readReg(rs1: Int, rs2: Int): (BigInt, BigInt) = {
        c.io.read_reg_1.poke(rs1.U)
        c.io.read_reg_2.poke(rs2.U)
        c.clock.step(1)
        val r1 = c.io.read_data_1.peek().litValue
        val r2 = c.io.read_data_2.peek().litValue
        (r1, r2)
      }

      // 🧠 Step 1: Initially all registers = 0
      val (r1_0, r2_0) = readReg(1, 2)
      assert(r1_0 == 0 && r2_0 == 0, "Initial registers should be 0")

      // 🧠 Step 2: Write to register 5 and read back
      writeReg(5, 123)
      val (r1_5, _) = readReg(5, 0)
      assert(r1_5 == 123, "Register 5 should contain 123")

      // 🧠 Step 3: Write to register 10 and 15, read both
      writeReg(10, 555)
      writeReg(15, 999)
      val (r1_10, r2_15) = readReg(10, 15)
      assert(r1_10 == 555 && r2_15 == 999, "Registers 10 and 15 should contain 555 and 999")

      // 🧠 Step 4: Verify x0 (reg 0) always returns 0 even if written
      writeReg(0, 1111)
      val (r1_0_after, _) = readReg(0, 5)
      assert(r1_0_after == 0, "Register 0 should always stay 0")

      // 🧠 Step 5: Check simultaneous read and write behavior
      writeReg(7, 321)
      val (r1_7, r2_5) = readReg(7, 5)
      assert(r1_7 == 321 && r2_5 == 123, "Register 7 and 5 read correctly after writes")
    }
  }
}
