package student

type CreateStudentRequest struct {
	FullName string `json:"full_name" validate:"required,min=1,max=100"`
	ClassID  string `json:"class_id" validate:"required"`
}

type StudentResponse struct {
	ID        string `json:"id"`
	FullName  string `json:"full_name"`
	ClassID   string `json:"class_id"`
	CreatedAt string `json:"created_at"`
}
