package com.example.movieapp.data.model.details.cast;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MovieCastApiResponse {

    @SerializedName("cast")
    private List<CastMember> cast;

    public MovieCastApiResponse(List<CastMember> cast) {
        this.cast = cast;
    }

    public List<CastMember> getCast() {
        return cast;
    }

    public void setCast(List<CastMember> cast) {
        this.cast = cast;
    }

    public static class CastMember {
        @SerializedName("name")
        private String name;

        public CastMember(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}