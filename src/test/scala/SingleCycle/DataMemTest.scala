package SingleCycle

import chisel3._
import chiseltest._
import org.scalatest._

class DataMemTest extends FreeSpec with ChiselScalatestTester {

  "Data Memory should correctly read and write values" in {
    // Use 32-bit data width, 5-bit address (for 32 entries)
    test(new DataMem(Parameters(32, 5))) { c =>

      // Helper function for writing
      def write(addr: Int, value: Int): Unit = {
        c.io.addr.poke(addr.U)
        c.io.data_in.poke(value.U)
        c.io.wr_en.poke(true.B)
        c.clock.step(1)
      }

      // Helper function for reading
      def read(addr: Int, expected: Int): Unit = {
        c.io.addr.poke(addr.U)
        c.io.wr_en.poke(false.B)
        c.clock.step(1)
        c.io.data_out.expect(expected.U)
      }

      // 🧠 Step 1: Write to memory
      write(0, 42)
      write(1, 99)
      write(5, 1234)
      write(10, 9999)

      // 🧠 Step 2: Read back
      read(0, 42)
      read(1, 99)
      read(5, 1234)
      read(10, 9999)

      // 🧠 Step 3: Overwrite a value and check again
      write(1, 555)
      read(1, 555)

      // 🧠 Step 4: Read from unwritten address → expect default 0
      read(20, 0)
    }
  }
}
