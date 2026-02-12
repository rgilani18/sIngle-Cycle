package SingleCycle
import chisel3._
import chisel3.util._

object Opcode {
  val R_TYPE = "b0110011".U(7.W)
  val I_TYPE = "b0010011".U(7.W)
  val S_TYPE = "b0100011".U(7.W)
  val B_TYPE = "b1100011".U(7.W)
  val LOAD   = "b0000011".U(7.W)
  val JAL    = "b1101111".U(7.W)
  val JALR   = "b1100111".U(7.W)
  val LUI    = "b0110111".U(7.W)
  val AUIPC  = "b0010111".U(7.W)
}


class ControlUnit extends Module {
  val io = IO(new Bundle {
    val opcode      = Input(UInt(7.W))
    val reg_write   = Output(Bool())
    val mem_write   = Output(Bool())
    val mem_read    = Output(Bool())
    val mem_to_reg  = Output(Bool())
    val alu_src     = Output(Bool())
    val branch      = Output(Bool())
    val jump        = Output(Bool())
    val alu_op      = Output(UInt(2.W))
    val lui   = Output(Bool())
    val auipc = Output(Bool())


  })

 
  io.reg_write  := false.B
  io.mem_write  := false.B
  io.mem_read   := false.B
  io.mem_to_reg := false.B
  io.alu_src    := false.B
  io.branch     := false.B
  io.jump       := false.B
  io.alu_op     := 0.U(2.W)
  io.lui   := false.B
  io.auipc := false.B


  
  switch(io.opcode) {
    is(Opcode.R_TYPE) { 
      io.reg_write := true.B
      io.alu_src   := false.B
      io.alu_op    := "b10".U
    }

    is(Opcode.I_TYPE) { 
      io.reg_write := true.B
      io.alu_src   := true.B
      io.alu_op    := "b10".U
    }

    is(Opcode.LOAD) { 
      io.reg_write  := true.B
      io.alu_src    := true.B
      io.mem_read   := true.B
      io.mem_to_reg := true.B
      io.alu_op     := "b00".U
    }

    is(Opcode.S_TYPE) { 
      io.alu_src   := true.B
      io.mem_write := true.B
      io.alu_op    := "b00".U
    }

    is(Opcode.B_TYPE) { 
      io.branch  := true.B
      io.alu_op  := "b01".U
    }

    is(Opcode.JAL) {
      io.reg_write := true.B
      io.jump      := true.B
      io.alu_op    := "b11".U
    }
    is(Opcode.JALR) { 
  io.reg_write := true.B
  io.alu_src   := true.B
  io.jump      := true.B
  io.alu_op    := "b11".U  
}
    
is(Opcode.LUI) {
  io.reg_write := true.B
<<<<<<< HEAD
  io.lui       := true.B   
=======
  io.alu_src   := true.B
  io.alu_op    := "b11".U
>>>>>>> 8396087d2b87e69fdee8f371132dbd739b828edb
}
is(Opcode.AUIPC) {
  io.reg_write := true.B
<<<<<<< HEAD
  io.auipc     := true.B   
  io.alu_src   := true.B   
  io.alu_op    := "b00".U  
=======
  io.alu_src   := true.B
  io.alu_op    := "b11".U
>>>>>>> 8396087d2b87e69fdee8f371132dbd739b828edb
}
}

  }

