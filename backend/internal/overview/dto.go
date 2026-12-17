package overview

type ClassOverviewResponse struct {
	ID           string `json:"id"`
	Name         string `json:"name"`
	Grade        string `json:"grade"`
	StudentCount int32  `json:"student_count"`
	Marked       bool   `json:"marked"`
}
