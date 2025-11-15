package model

trait Dto {
  def id: String
}

case class Order(id: String, number: String, total: Long) extends Dto


