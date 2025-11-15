import model.{Order, SourceBatch, SourceConnector, TargetConnector}

import scala.util.{Failure, Random, Success, Try}

object Main extends App {
  val reportSuccess: TransferReport = new Transfer(new RandomSourceConnector, new ConsoleTargetConnector).transfer()
  val reportFailed: TransferReport = new Transfer(new RandomSourceConnector, new ConsoleTargetConnector(fail = true)).transfer()

  printReport(reportSuccess)
  printReport(reportFailed)

  def printReport(report: TransferReport): Unit = {
    println(
      s"""Transfer completed:
         |Completed: ${report.completed}
         |Success: ${report.success}
         |Failed: ${report.failed}
         |Error: ${report.error}
         |""".stripMargin)
  }
}

class RandomSourceConnector extends SourceConnector[Order] {

  private def randomOrder(resumeToken: Option[String]): Order = {
    val id = Random.nextLong().toString
    val number = Random.nextLong().toString
    val total = Random.nextLong()
    Order(id, number, total)
  }

  override def read(resumeToken: Option[String]): Try[SourceBatch[Order]] = {
    val token = resumeToken.fold(0L)(_.toLong)
    val orders = (1 to 10).map { _ => randomOrder(resumeToken) }
    val nextToken = (token + 10).toString
    Success(SourceBatch(orders, nextToken, token < 100, 2))
  }
}

class ConsoleTargetConnector(fail: Boolean = false) extends TargetConnector[Order] {
  private var failCountdown = 10
  override def write(data: Seq[Order]): Try[Long] = {
    if (fail && failCountdown  == 0) {
      return Failure(new Exception("No db connection"))
    } else {
      failCountdown -= 1
    }
    var failed = 0L
    data.foreach { order =>
      if (Random.nextInt(8) == 0) {
        failed += 1
      } else {
        println(s"Writing order: $order")
      }
    }
    Success(failed)
  }
}
