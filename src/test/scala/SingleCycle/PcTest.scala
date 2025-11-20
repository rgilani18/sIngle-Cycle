package SingleCycle

import chisel3._
import chiseltest._
import org.scalatest._

class PcTest extends FreeSpec with ChiselScalatestTester {

  "Program Counter should update and output correct PC and PC+4" in {
    test(new Pc) { c =>

      // Step 1: Initially, PC = 0
      c.io.pc_out.expect(0.U)
      c.io.pc_out4.expect(4.U)

      // Step 2: Load new PC value (e.g., 100)
      c.io.in.poke(100.U)
      c.clock.step(1) // advance clock to register the new value
      c.io.pc_out.expect(100.U)
      c.io.pc_out4.expect(104.U)

      // Step 3: Load another PC value (e.g., 200)
      c.io.in.poke(200.U)
      c.clock.step(1)
      c.io.pc_out.expect(200.U)
      c.io.pc_out4.expect(204.U)

      // Step 4: Sequential increments simulation
      for (i <- 0 until 5) {
        val nextPc = (200 + i * 4)
        c.io.in.poke((nextPc + 4).U)
        c.clock.step(1)
        c.io.pc_out.expect((nextPc + 4).U)
        c.io.pc_out4.expect((nextPc + 8).U)
      }
    }
  }
}
