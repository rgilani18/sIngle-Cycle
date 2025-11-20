package SingleCycle
import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFile



class InstrucMem extends Module{
    val io=IO(new Bundle{
        val addr=Input(UInt(32.W))
        val inst=Output(UInt(32.W))



    })
    val inst_mem=Mem(1024,UInt(32.W))
    loadMemoryFromFile(inst_mem,"/home/rgilani/Scala-Chisel-Learning-Journey/src/main/scala/SingleCycle/xyz.txt")

    io.inst:=inst_mem.read(io.addr >> 2)

}