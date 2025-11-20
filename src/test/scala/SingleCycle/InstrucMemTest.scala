package SingleCycle

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class InstrucMemTest extends FreeSpec with ChiselScalatestTester {
  "Instruction Memory Test " in {
    test(new InstrucMem) { c =>

     c.io.addr.poke(0.U)
    c.clock.step(1)
        
    }
  }
}
