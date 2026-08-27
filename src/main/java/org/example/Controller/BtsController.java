package org.example.Controller;


import org.example.DTO.ApiResponse;
import org.example.DTO.InsertRequest;
import org.example.DTO.SearchResult;
import org.example.Service.BtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bts")
public class BtsController {


    @Autowired
    BtsService btsService;


    @PostMapping("/insert")

    public ResponseEntity<ApiResponse<?>> insertData(@RequestBody InsertRequest insertRequest){
        if(insertRequest == null && insertRequest.value() == null){

            return  ResponseEntity.badRequest().body(
                    new ApiResponse<>(
                            false,
                            "Value is null",
                            null
                    )
            );
        }

        Boolean insertedData = btsService.insert(insertRequest.value());

        if(!insertedData){

            return  ResponseEntity.ok().body(
                    new ApiResponse<>(
                            true,
                            "Duplicate value ignored",
                            insertRequest
                    )
            );
        }

        return  ResponseEntity
                .status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        true,
                        "Value Inserted Successfully",
                        insertRequest
                )
        );
    }


    @GetMapping("/search")
    public  ResponseEntity<SearchResult> searchData(@RequestParam int value){

        SearchResult searchResult=btsService.serachNode(value);

        if(!searchResult.found()){
            return  ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(searchResult);
        }

        return  ResponseEntity.ok(searchResult);
    }

    @DeleteMapping("delete")
    public ResponseEntity<ApiResponse<?>> deleteData(@RequestParam int value){

        boolean delete = btsService.delete(value);
        if(!delete){
            return  ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(
                            new ApiResponse<>(false,"Value not found" ,null)
                    );
        }
        return  ResponseEntity
                .status(HttpStatus.FOUND)
                .body(
                        new ApiResponse<>(true,"Value Deleted" ,value)
                );
    }




}
