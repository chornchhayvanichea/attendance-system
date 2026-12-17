package attendance

type RosterStudent struct {
	ID       string  `json:"id"`
	FullName string  `json:"full_name"`
	ClassID  string  `json:"class_id"`
	Status   *string `json:"status"`
}

type RecordRequest struct {
	StudentID string `json:"student_id" validate:"required"`
	Status    string `json:"status" validate:"required,oneof=present absent late"`
}

type SaveRequest struct {
	Date    string          `json:"date" validate:"required,datetime=2006-01-02"`
	Records []RecordRequest `json:"records" validate:"required,min=1,dive"`
}

type SaveResponse struct {
	Saved int `json:"saved"`
}
