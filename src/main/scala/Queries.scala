object Queries {
  def query_1(db: Database, ageLimit: Int, cities: List[String]): Option[Table] = {
    val customersTable = db.tables.find(_.tableName == "Customers").getOrElse(return None)

    val filtered = customersTable.tableData.filter { row =>
      val age = row.get("age").flatMap(a => scala.util.Try(a.toInt).toOption).getOrElse(0)
      val city = row.get("city").getOrElse("")
      age > ageLimit && cities.contains(city)
    }

    val sorted = filtered.sortBy(row => row.get("id").flatMap(id => scala.util.Try(id.toInt).toOption).getOrElse(0))

    if (sorted.isEmpty) None else Some(customersTable.copy(tableData = sorted))
  }

  def query_2(db: Database, date: String, employeeID: Int): Option[Table] = {
    db.tables.find(_.tableName.toLowerCase == "orders") match {
      case Some(ordersTable) =>
        val filteredData = ordersTable.tableData.filter { row =>
          val orderDateStr = row.getOrElse("date", "")
          val orderEmployeeID = row.getOrElse("employee_id", "").toInt
          
          orderDateStr > date && orderEmployeeID != employeeID
        }


        val selectedData = filteredData.map { row =>
          Map(
            "order_id" -> row.getOrElse("order_id", ""),
            "cost" -> row.getOrElse("cost", "")
          )
        }
        
        val sortedData = selectedData.sortBy(row => row("cost").toInt)(Ordering[Int].reverse)
        
        Some(Table("OrdersFiltered", sortedData))

      case None =>
        println("ERROR: Orders table not found!")
        None
    }
  }


  def query_3(db: Database, minCost: Int): Option[Table] = {
    db.tables.find(_.tableName.toLowerCase == "orders") match {
      case Some(ordersTable) =>
        val filteredData = ordersTable.tableData.filter { row =>
          val costStr = row.getOrElse("cost", "0")
          val cost = scala.util.Try(costStr.toInt).getOrElse(0)
          cost > minCost
        }

        val selectedData = filteredData.map { row =>
          Map(
            "order_id" -> row.getOrElse("order_id", ""),
            "employee_id" -> row.getOrElse("employee_id", ""),
            "cost" -> row.getOrElse("cost", "")
          )
        }

        val sortedData = selectedData.sortBy { row =>
          scala.util.Try(row("employee_id").toInt).getOrElse(0)
        }

        Some(Table("Ref", sortedData))

      case None =>
        println("ERROR: Orders table not found!")
        None
    }
  }


}
