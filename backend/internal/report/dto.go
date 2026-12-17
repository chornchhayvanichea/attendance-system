package report

type StudentSummary struct {
	ID       string `json:"id"`
	FullName string `json:"full_name"`
	Present  int32  `json:"present"`
	Absent   int32  `json:"absent"`
	Late     int32  `json:"late"`
	Percent  int32  `json:"percent"`
}

type AttendanceReportResponse struct {
	ClassID   string           `json:"class_id"`
	ClassName string           `json:"class_name"`
	From      string           `json:"from"`
	To        string           `json:"to"`
	Students  []StudentSummary `json:"students"`
}
