package com.example

val weekdays = listOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday")

fun timetableHTML(table: MutableList<MutableList<String>>): String{
    
    var rows: String = ""
    for (days in table){
        var dayNumber: Int = days[0].toInt()
        var dayName: String = weekdays[dayNumber -1]
        
        rows +=("<tr><th>" + dayName + "</th>")
        
        for(i in (1..9)){
            if (days[i] == "1"){
                rows += "<td class=\"busy\">Busy</td>"
            }
            else{
                rows += "<td class=\"free\">Free</td>"
            }
        }
        rows += "</tr>"
    }
    return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>My Timetable</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@picocss/pico@2/css/pico.min.css">
  <style>
    .busy { background: #f8d7da; text-align: center; }
    .free { background: #d4edda; text-align: center; }
  </style>
</head>
<body>
<main class="container">
  <h1>My Timetable</h1>
  <a href="/home" role="button" class="outline">Back</a>

  <div class="overflow-auto">
  <table>
    <thead>
      <tr>
        <th>Day</th>
        <th>9:00</th><th>10:00</th><th>11:00</th><th>12:00</th><th>13:00</th>
        <th>14:00</th><th>15:00</th><th>16:00</th><th>17:00</th>
      </tr>
    </thead>
    <tbody>
    $rows
    </tbody>
  </table>
  </div>
</main>
</body>
</html>
    """.trimIndent()
}
