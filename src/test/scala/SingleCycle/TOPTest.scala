package SingleCycle
import chisel3._
import org.scalatest._
import chiseltest._

class TOPTest extends FreeSpec with ChiselScalatestTester{
    "top test " in {
    test(new TOP()){c=>
   c.clock.step(21)
   }
   }
   }