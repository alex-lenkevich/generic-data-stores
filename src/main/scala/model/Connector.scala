package model

import scala.util.Try

case class SourceBatch[T <: Dto](data: List[T], resumeToken: String, hasMore: Boolean, failed: Long)

trait SourceConnector[T <: Dto] {
  def read(resumeToken: Option[String]): Try[SourceBatch[T]]
}

trait TargetConnector[T <: Dto] {
  def write(data: List[T]): Try[Unit]
}

