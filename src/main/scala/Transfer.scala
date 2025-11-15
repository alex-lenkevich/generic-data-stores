import model.{Dto, SourceConnector, TargetConnector}

import scala.util.{Failure, Success, Try}

case class TransferReport(success: Long, failed: Long, completed: Boolean, error: Option[Throwable])

class Transfer[T <: Dto](source: SourceConnector[T], target: TargetConnector[T]) {

  def transfer(): TransferReport = {
    var resumeToken: Option[String] = None
    var hasMore: Boolean = true
    var success = 0L
    var failed = 0L

    while (hasMore) {
      {
        for {
          batch <- source.read(resumeToken)
          writeErrors <- target.write(batch.data)
        } yield batch -> writeErrors
      } match {
        case Success((batch, writeErrors)) =>
          success += batch.data.size
          failed += batch.failed + writeErrors
          resumeToken = Some(batch.resumeToken)
          hasMore = batch.hasMore
        case Failure(err) =>
          return TransferReport(success, failed, completed = false, Some(err))
      }
    }
    TransferReport(success, failed, completed = true, None)

  }

}
