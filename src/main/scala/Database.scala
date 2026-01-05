case class Database(tables: List[Table]) {
  // TODO 3.0
  override def toString: String = s"Database with ${tables.length} table(s): " + tables.map(_.tableName).mkString(", ")

  // TODO 3.1
  def insert(tableName: String): Database = {
    if (tables.exists(_.tableName == tableName)) {
      println(s"Table with name '$tableName' already exists.")
      this
    } else {
      val newTable = Table(tableName, List())
      copy(tables = tables :+ newTable)
    }
  }

  def update(tableName: String, newTable: Table): Database = {
    val updatedTables = tables.map {
      case table if table.tableName == tableName => newTable
      case table => table
    }
    copy(tables = updatedTables)
  }


  def delete(tableName: String): Database = {
    val updatedTables = tables.filterNot(_.tableName == tableName)
    copy(tables = updatedTables)
  }

  def selectTables(tableNames: List[String]): Option[Database] = {
    val selectedTables = tables.filter(t => tableNames.contains(t.tableName))

    if (selectedTables.isEmpty) {
      None
    } else {
      Some(copy(tables = selectedTables))
    }
  }

  // TODO 3.5
  def apply(index: Int): Table = {
    if (index >= 0 && index < tables.length) {
      tables(index)
    } else {
      throw new IndexOutOfBoundsException(s"Table not found at index $index")
    }
  }
}
