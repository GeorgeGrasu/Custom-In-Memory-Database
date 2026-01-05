type Row = Map[String, String]
type Tabular = List[Row]

case class Table (tableName: String, tableData: Tabular) {

  // TODO 1.0
  def header: List[String] = tableData.headOption.map(_.keys.toList).getOrElse(List.empty)
  def data: Tabular = tableData
  def name: String = tableName


  // TODO 1.1
  override def toString: String = {
    val headerRow = header.mkString(",")
    val dataRows = data.map(row => header.map(h => row.getOrElse(h, "")).mkString(","))
    (headerRow +: dataRows).mkString("\n")
  }

  // TODO 1.3
  def insert(row: Row): Table = {
    if (tableData.contains(row)) {
      this.copy(tableData = tableData)
    } else {
      copy(tableData = tableData :+ row)
    }
  }

  // TODO 1.4
  def delete(row: Row): Table = {
    copy(tableData = tableData.filterNot(_ == row))
  }

  // TODO 1.5
  def sort(column: String, ascending: Boolean = true): Table = {
    val sortedData = tableData.sortBy(row => row.getOrElse(column, ""))
    val finalData = if (ascending) sortedData else sortedData.reverse
    Table(tableName, finalData)
  }

  // TODO 1.6
  def select(columns: List[String]): Table = {
    val newData = tableData.map { row =>
      columns.map(col => col -> row.getOrElse(col, "")).toMap
    }
    Table(tableName, newData)
  }

  // TODO 1.7
  // Construiti headerele noi concatenand numele tabelei la headere
  def cartesianProduct(otherTable: Table): Table = {
    val prefixRow1 = tableData.map { row =>
      row.map { case (k, v) => s"${tableName}.$k" -> v }
    }

    val prefixRow2 = otherTable.tableData.map { row =>
      row.map { case (k, v) => s"${otherTable.tableName}.$k" -> v }
    }

    val newData = for {
      row1 <- prefixRow1
      row2 <- prefixRow2
    } yield row1 ++ row2

    Table(s"${tableName}_x_${otherTable.tableName}", newData)
  }


  // TODO 1.8
  def join(other: Table)(col1: String, col2: String): Table = {
    if (this == null || other == null) throw new IllegalArgumentException("One of the tables is null")

    (this.tableData, other.tableData) match {
      case (Nil, _) => other
      case (_, Nil) => this
      case _ =>
        val otherByKey = other.tableData.map(r => r.getOrElse(col2, "") -> r).toMap
        val thisKeys = this.tableData.map(_.getOrElse(col1, ""))
        val otherKeys = other.tableData.map(_.getOrElse(col2, ""))

        val matchedRows = this.tableData.flatMap { row =>
          val key = row.getOrElse(col1, "")
          otherByKey.get(key).map(otherRow => mergeRows(row, otherRow, col1, col2))
        }

        val onlyThisRows = this.tableData.filter(row => !otherByKey.contains(row.getOrElse(col1, "")))
          .map(row => mergeRows(row, Map.empty, col1, col2))

        val onlyOtherRows = other.tableData.filter(row => !thisKeys.contains(row.getOrElse(col2, "")))
          .map(row => mergeRows(Map.empty, row, col1, col2))

        Table(this.tableName + "_join_" + other.tableName, matchedRows ++ onlyThisRows ++ onlyOtherRows)
    }
  }

  private def mergeRows(a: Row, b: Row, col1: String, col2: String): Row = {
    val keysA = a.keys.toSet
    val keysB = b.keys.toSet
    val keys = (keysA ++ keysB - col2) + col1

    keys.flatMap { key =>
      val va = a.getOrElse(key, "")
      val vb = if (key == col1) b.getOrElse(col2, "") else b.getOrElse(key, "")
      if (va.nonEmpty && vb.nonEmpty && va != vb) {
        Some(key -> s"$va;$vb")
      } else {
        Some(key -> (if (va.nonEmpty) va else vb))
      }
    }.toMap
  }

  // TODO 2.3
  def filter(f: FilterCond): Table = {
    val filteredData = tableData.filter { row =>
      f.eval(row) match {
        case Some(true) => true
        case _ => false
      }
    }
    Table(tableName, filteredData)
  }
  
  // TODO 2.4
  def update(f: FilterCond, updates: Map[String, String]): Table = {
    val updatedData = tableData.map { row =>
      f.eval(row) match {
        case Some(true) => row ++ updates 
        case _ => row 
      }
    }
    Table(tableName, updatedData)
  }


  // TODO 3.5
  // Implement indexing
  def apply(index: Int): Option[Row] = {
    if (index >= 0 && index < tableData.size) Some(tableData(index))
    else None
  }
}

object Table {
  // TODO 1.2
  def fromCSV(csv: String): Table = {
    val lines = csv.split("\n").toList.map(_.trim).filter(_.nonEmpty)
    val headers = lines.head.split(",").toList.map(_.trim)
    val data = lines.tail.map { line =>
      val values = line.split(",").toList.map(_.trim)
      headers.zip(values).toMap
    }
    Table("UnnamedTable", data)
  }

  // TODO 1.9
  def apply(name: String, s: String): Table = {
    val lines = s.split("\n").toList.map(_.trim).filter(_.nonEmpty)
    val headers = lines.head.split(",").toList.map(_.trim)
    val data = lines.tail.map { line =>
      val values = line.split(",").toList.map(_.trim)
      headers.zip(values).toMap
    }
    Table(name, data)
  }
}