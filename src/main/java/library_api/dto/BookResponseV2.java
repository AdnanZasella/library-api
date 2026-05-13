package library_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookResponseV2 {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private int publishedYear;
    private boolean available;
}
