Item images live here. Store only the filename in the database
(e.g. `mug.jpg`) and reference it in a template as:

    <img th:src="@{'/images/' + ${item.imageFile}}" alt="">

No file-upload handling: the admin "add item" form takes a filename
or an external URL string.
