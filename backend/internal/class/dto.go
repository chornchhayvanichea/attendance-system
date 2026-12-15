package class

type ClassRequest struct {
	Name      string  `json:"name" validate:"required,min=1,max=100"`
	Grade     string  `json:"grade" validate:"required,min=1,max=32"`
	TeacherID *string `json:"teacher_id"`
}

type ClassResponse struct {
	ID        string  `json:"id"`
	Name      string  `json:"name"`
	Grade     string  `json:"grade"`
	TeacherID *string `json:"teacher_id"`
	CreatedAt string  `json:"created_at"`
	UpdatedAt string  `json:"updated_at"`
}
